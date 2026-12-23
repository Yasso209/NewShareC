package com.newsharec.app.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import com.newsharec.app.R
import java.io.File
import java.io.IOException
import java.util.Locale

private const val SERVICE_ID = "com.newsharec.app"

private data class NearbyPeer(val id: String, val name: String)
private data class IncomingRequest(val id: String, val name: String, val digits: String)

@Composable
fun NearbyShareScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val client = remember(context) { Nearby.getConnectionsClient(context) }

    val peers = remember { mutableStateListOf<NearbyPeer>() }
    var status by remember { mutableStateOf(context.getString(R.string.nearby_idle)) }
    var searching by remember { mutableStateOf(false) }
    var connectedId by remember { mutableStateOf<String?>(null) }
    var connectedName by remember { mutableStateOf("") }
    var incoming by remember { mutableStateOf<IncomingRequest?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var transferLabel by remember { mutableStateOf("") }

    val pendingNames = remember { mutableMapOf<Long, String>() }
    val incomingFiles = remember { mutableMapOf<Long, Payload>() }

    fun saveIncomingFile(payload: Payload, displayName: String) {
        val sourceUri = payload.asFile()?.asUri() ?: throw IOException("Received file is unavailable")
        val resolver = context.contentResolver
        val safeName = displayName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._ -]"), "_").take(100)
            .ifBlank { "NewShareC-" + payload.id + ".bin" }
        try {
            resolver.openInputStream(sourceUri)?.use { input ->
                if (Build.VERSION.SDK_INT >= 29) {
                    val extension = safeName.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                        put(MediaStore.MediaColumns.MIME_TYPE,
                            MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "application/octet-stream")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/New ShareC")
                    }
                    val destination = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IOException("Could not create destination file")
                    try {
                        resolver.openOutputStream(destination)?.use { output -> input.copyTo(output) }
                            ?: throw IOException("Could not open destination file")
                    } catch (error: Exception) {
                        resolver.delete(destination, null, null)
                        throw error
                    }
                } else {
                    val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "New ShareC")
                    if (!directory.exists() && !directory.mkdirs()) throw IOException("Could not create Downloads folder")
                    File(directory, safeName).outputStream().use { output -> input.copyTo(output) }
                }
            } ?: throw IOException("Could not open received file")
            resolver.delete(sourceUri, null, null)
            status = context.getString(R.string.nearby_file_saved, safeName)
            transferLabel = safeName
            progress = 1f
        } catch (error: Exception) {
            status = context.getString(R.string.nearby_save_failed, error.localizedMessage ?: "Unknown error")
        }
    }

    val payloadCallback = remember(client) {
        object : PayloadCallback() {
            override fun onPayloadReceived(endpointId: String, payload: Payload) {
                if (payload.type == Payload.Type.BYTES) {
                    val message = payload.asBytes()?.toString(Charsets.UTF_8).orEmpty()
                    if (message.startsWith("META|")) {
                        val parts = message.split('|', limit = 3)
                        if (parts.size == 3) parts[1].toLongOrNull()?.let { pendingNames[it] = parts[2] }
                    }
                } else if (payload.type == Payload.Type.FILE) {
                    incomingFiles[payload.id] = payload
                    transferLabel = pendingNames[payload.id] ?: context.getString(R.string.nearby_receiving_file)
                    progress = 0f
                }
            }

            override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
                if (update.totalBytes > 0L) {
                    progress = (update.bytesTransferred.toFloat() / update.totalBytes.toFloat()).coerceIn(0f, 1f)
                }
                if (update.status == PayloadTransferUpdate.Status.SUCCESS) {
                    incomingFiles.remove(update.payloadId)?.let { file ->
                        saveIncomingFile(file, pendingNames.remove(update.payloadId)
                            ?: ("NewShareC-" + update.payloadId + ".bin"))
                    }
                    if (incomingFiles.isEmpty()) progress = 1f
                } else if (update.status == PayloadTransferUpdate.Status.FAILURE) {
                    status = context.getString(R.string.nearby_transfer_failed)
                }
            }
        }
    }

    val lifecycleCallback = remember(client, payloadCallback) {
        object : ConnectionLifecycleCallback() {
            override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
                incoming = IncomingRequest(endpointId, connectionInfo.endpointName, connectionInfo.authenticationDigits)
                status = context.getString(R.string.nearby_confirm_code)
            }

            override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
                if (result.status.isSuccess) {
                    connectedId = endpointId
                    connectedName = peers.firstOrNull { it.id == endpointId }?.name ?: incoming?.name.orEmpty()
                    incoming = null
                    searching = false
                    status = context.getString(R.string.nearby_connected)
                    client.stopDiscovery()
                    client.stopAdvertising()
                } else {
                    incoming = null
                    connectedId = null
                    status = context.getString(R.string.nearby_connection_failed)
                }
            }

            override fun onDisconnected(endpointId: String) {
                if (connectedId == endpointId) {
                    connectedId = null
                    connectedName = ""
                    status = context.getString(R.string.nearby_disconnected)
                }
            }
        }
    }

    val discoveryCallback = remember(lifecycleCallback) {
        object : EndpointDiscoveryCallback() {
            override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
                peers.removeAll { it.id == endpointId }
                peers.add(NearbyPeer(endpointId, info.endpointName))
            }
            override fun onEndpointLost(endpointId: String) {
                peers.removeAll { it.id == endpointId }
            }
        }
    }

    val startSearch: () -> Unit = {
        peers.clear()
        status = context.getString(R.string.nearby_searching)
        searching = true
        val strategy = Strategy.P2P_POINT_TO_POINT
        client.startAdvertising(
            Build.MODEL.ifBlank { "Android device" }, SERVICE_ID, lifecycleCallback,
            AdvertisingOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { error ->
            status = context.getString(R.string.nearby_start_failed, error.localizedMessage ?: "")
            searching = false
        }
        client.startDiscovery(
            SERVICE_ID, discoveryCallback,
            DiscoveryOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { error ->
            status = context.getString(R.string.nearby_start_failed, error.localizedMessage ?: "")
            searching = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) startSearch()
        else status = context.getString(R.string.nearby_permission_denied)
    }

    fun requiredPermissions(): Array<String> = when {
        Build.VERSION.SDK_INT >= 33 -> arrayOf(
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.NEARBY_WIFI_DEVICES
        )
        Build.VERSION.SDK_INT >= 31 -> arrayOf(
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.ACCESS_FINE_LOCATION
        )
        Build.VERSION.SDK_INT >= 29 -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        else -> arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    val openFiles = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        val endpoint = connectedId
        if (endpoint == null) {
            status = context.getString(R.string.nearby_not_connected)
        } else {
            uris.forEach { uri ->
                try {
                    val displayName = queryDisplayName(context, uri)
                    val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                        ?: throw IOException("Cannot open selected file")
                    val payload = Payload.fromFile(descriptor)
                    pendingNames[payload.id] = displayName
                    val metadata = "META|" + payload.id + "|" + displayName
                    client.sendPayload(endpoint, Payload.fromBytes(metadata.toByteArray(Charsets.UTF_8)))
                    client.sendPayload(endpoint, payload)
                    transferLabel = displayName
                    status = context.getString(R.string.nearby_sending_file, displayName)
                    progress = 0f
                } catch (error: Exception) {
                    status = context.getString(R.string.nearby_send_failed, error.localizedMessage ?: "")
                }
            }
        }
    }

    DisposableEffect(client) {
        onDispose {
            client.stopDiscovery()
            client.stopAdvertising()
            client.stopAllEndpoints()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(stringResource(R.string.share_screen_title), style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.share_screen_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(status, style = MaterialTheme.typography.bodyLarge)
                    if (connectedId != null) {
                        Text(stringResource(R.string.nearby_connected_to, connectedName),
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Button(onClick = { openFiles.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.nearby_choose_files))
                        }
                        OutlinedButton(onClick = {
                            client.disconnectFromEndpoint(connectedId!!)
                            connectedId = null
                            connectedName = ""
                            status = context.getString(R.string.nearby_disconnected)
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.nearby_disconnect))
                        }
                    } else if (searching) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        OutlinedButton(onClick = {
                            client.stopDiscovery()
                            client.stopAdvertising()
                            searching = false
                            status = context.getString(R.string.nearby_stopped)
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.nearby_stop))
                        }
                    } else {
                        Button(onClick = {
                            val missing = requiredPermissions().filter {
                                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
                            }
                            if (missing.isEmpty()) startSearch() else permissionLauncher.launch(missing.toTypedArray())
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.nearby_find_devices))
                        }
                    }
                    if (transferLabel.isNotBlank()) {
                        Text(transferLabel, style = MaterialTheme.typography.labelMedium)
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        if (incoming != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.nearby_request_from, incoming!!.name),
                            style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.nearby_code, incoming!!.digits),
                            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.nearby_verify_code_hint))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = {
                                val request = incoming ?: return@Button
                                client.acceptConnection(request.id, payloadCallback)
                                status = context.getString(R.string.nearby_request_accepted)
                            }, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.nearby_accept))
                            }
                            OutlinedButton(onClick = {
                                val request = incoming ?: return@OutlinedButton
                                client.rejectConnection(request.id)
                                incoming = null
                                status = context.getString(R.string.nearby_request_rejected)
                            }, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.nearby_reject))
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.nearby_devices), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(peers.size.toString(), color = MaterialTheme.colorScheme.primary)
            }
        }
        if (peers.isEmpty()) {
            item {
                Text(stringResource(R.string.nearby_no_devices),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(peers, key = { it.id }) { peer ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(peer.name, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(R.string.nearby_device_found),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = {
                            status = context.getString(R.string.nearby_requesting, peer.name)
                            client.requestConnection(Build.MODEL.ifBlank { "Android device" }, peer.id, lifecycleCallback)
                                .addOnFailureListener { error ->
                                    status = context.getString(R.string.nearby_connection_failed_detail, error.localizedMessage ?: "")
                                }
                        }, enabled = connectedId == null && incoming == null) {
                            Text(stringResource(R.string.nearby_connect))
                        }
                    }
                }
            }
        }
        item {
            Text(stringResource(R.string.nearby_safety_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String {
    var name: String? = null
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) name = cursor.getString(index)
        }
    }
    return name?.substringAfterLast('/')?.substringAfterLast('\\')?.take(120)?.ifBlank { null } ?: "shared-file"
}
