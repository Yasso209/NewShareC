package com.newsharec.app.ui.screens

import android.app.Activity
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.nfc.Ndef
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.hardware.ConsumerIrManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build
import com.google.android.gms.mlkit.vision.codescanner.GmsBarcodeScanning
import com.newsharec.app.R

@Composable
fun ScannerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity
    val nfcAdapter = remember { NfcAdapter.getDefaultAdapter(context) }
    val irManager = remember {
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    }
    var nfcScanning by remember { mutableStateOf(false) }
    var nfcResult by remember { mutableStateOf(context.getString(R.string.nfc_ready)) }
    var qrResult by remember { mutableStateOf(context.getString(R.string.qr_not_scanned)) }
    var btResult by remember { mutableStateOf(context.getString(R.string.status_not_checked)) }

    DisposableEffect(nfcScanning, nfcAdapter, activity) {
        if (nfcScanning && nfcAdapter != null && nfcAdapter.isEnabled && activity != null) {
            val callback = NfcAdapter.ReaderCallback { tag ->
                val tech = tag.techList.map { it.substringAfterLast('.') }.distinct().joinToString(", ")
                val publicContent = readPublicNdef(context, tag)
                val display = if (publicContent.isBlank()) {
                    context.getString(R.string.nfc_tag_detected, tech)
                } else {
                    context.getString(R.string.nfc_tag_data, tech, publicContent)
                }
                Handler(Looper.getMainLooper()).post {
                    nfcResult = display
                    nfcScanning = false
                }
            }
            nfcAdapter.enableReaderMode(
                activity,
                callback,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V,
                null
            )
        } else if (nfcScanning && (nfcAdapter == null || !nfcAdapter.isEnabled)) {
            nfcResult = context.getString(R.string.nfc_unavailable)
        }
        onDispose {
            if (activity != null && nfcAdapter != null) {
                runCatching { nfcAdapter.disableReaderMode(activity) }
            }
        }
    }

    val qrScannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = GmsBarcodeScanning.getClient(context).getScanResultFromIntent(result.data)
            qrResult = barcode?.rawValue ?: context.getString(R.string.qr_empty_result)
        }
    }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        btResult = if (granted) readBluetoothState(context)
            else context.getString(R.string.bt_permission_denied)
    }

    fun checkBluetooth() {
        if (Build.VERSION.SDK_INT >= 31 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            btResult = readBluetoothState(context)
        }
    }

    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.scanner_title), style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.scanner_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.nfc_reader_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.nfc_reader_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(nfcResult, style = MaterialTheme.typography.bodyMedium)
                if (nfcAdapter == null) {
                    Text(stringResource(R.string.nfc_no_hardware), color = MaterialTheme.colorScheme.error)
                } else if (!nfcAdapter.isEnabled) {
                    OutlinedButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                    }) { Text(stringResource(R.string.open_nfc_settings)) }
                } else {
                    Button(onClick = {
                        nfcScanning = !nfcScanning
                        if (nfcScanning) nfcResult = context.getString(R.string.nfc_waiting)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (nfcScanning) stringResource(R.string.nfc_stop)
                            else stringResource(R.string.nfc_scan_tag))
                    }
                }
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.qr_reader_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.qr_reader_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(qrResult, style = MaterialTheme.typography.bodyMedium)
                Button(onClick = {
                    val options = com.google.android.gms.mlkit.vision.codescanner.GmsBarcodeScannerOptions.Builder()
                        .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ALL_FORMATS)
                        .build()
                    GmsBarcodeScanning.getClient(context, options).startScan()
                        .addOnSuccessListener { barcode -> qrResult = barcode.rawValue ?: context.getString(R.string.qr_empty_result) }
                        .addOnCanceledListener { qrResult = context.getString(R.string.qr_cancelled) }
                        .addOnFailureListener { error -> qrResult = context.getString(R.string.qr_error, error.localizedMessage ?: "") }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.qr_scan_button))
                }
            }
        }

        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(stringResource(R.string.device_signals_title), style = MaterialTheme.typography.titleLarge)
                val hasIr = runCatching { irManager?.hasIrEmitter() == true }.getOrDefault(false)
                Text(stringResource(if (hasIr) R.string.ir_available else R.string.ir_unavailable))
                Text(stringResource(R.string.ir_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Divider()
                Text(stringResource(R.string.bluetooth_status, btResult))
                OutlinedButton(onClick = { checkBluetooth() }) {
                    Text(stringResource(R.string.check_bluetooth))
                }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                }) { Text(stringResource(R.string.open_bluetooth_settings)) }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                }) { Text(stringResource(R.string.open_wifi_settings)) }
            }
        }
    }
}

private fun readPublicNdef(context: Context, tag: Tag): String {
    val ndef = Ndef.get(tag) ?: return context.getString(R.string.nfc_no_ndef)
    return try {
        ndef.connect()
        val records = ndef.ndefMessage?.records.orEmpty()
        records.mapNotNull { record ->
            when {
                record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_TEXT) ->
                    decodeNdefText(record.payload)
                record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_URI) ->
                    record.toUri()?.toString()
                else -> null
            }
        }.filter { it.isNotBlank() }.take(5).joinToString("\n")
    } catch (_: Exception) {
        context.getString(R.string.nfc_read_error)
    } finally {
        runCatching { ndef.close() }
    }
}

private fun decodeNdefText(payload: ByteArray): String? {
    if (payload.isEmpty()) return null
    val status = payload[0].toInt() and 0xFF
    val languageLength = status and 0x3F
    if (payload.size <= languageLength + 1) return null
    val charset = if ((status and 0x80) == 0) Charsets.UTF_8 else Charsets.UTF_16
    return runCatching {
        String(payload, 1 + languageLength, payload.size - 1 - languageLength, charset)
    }.getOrNull()
}

private fun readBluetoothState(context: Context): String {
    return try {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter
        when {
            adapter == null -> context.getString(R.string.bt_not_supported)
            adapter.isEnabled -> context.getString(R.string.bt_enabled)
            else -> context.getString(R.string.bt_disabled)
        }
    } catch (_: SecurityException) {
        context.getString(R.string.bt_permission_denied)
    } catch (_: Exception) {
        context.getString(R.string.status_unknown)
    }
}
