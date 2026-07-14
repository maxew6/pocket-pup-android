package im.manus.pocketpup.feature.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.overlay.PetOverlayService

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val settings by viewModel.petSettings.collectAsState()
    val petState by viewModel.petState.collectAsState()
    val batteryStatus by viewModel.batteryStatus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Pocket Pup", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(text = "Pet Name: ${settings.name}")
        Text(text = "Current State: $petState")
        Text(text = "Battery: ${batteryStatus.percentage}% (${if (batteryStatus.isCharging) "Charging" else "Discharging"})")
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(onClick = {
            if (!Settings.canDrawOverlays(context)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            } else {
                val intent = Intent(context, PetOverlayService::class.java)
                if (settings.overlayEnabled) {
                    context.stopService(intent)
                    viewModel.toggleOverlay(false)
                } else {
                    context.startForegroundService(intent)
                    viewModel.toggleOverlay(true)
                }
            }
        }) {
            Text(if (settings.overlayEnabled) "Stop Pet" else "Start Pet")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onPetEvent(PetEvent.UserFedPet) }) { Text("Feed") }
            Button(onClick = { viewModel.onPetEvent(PetEvent.UserTapped) }) { Text("Greet") }
        }
        
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { viewModel.onPetEvent(PetEvent.UserRequestedSleep) }) { Text("Sleep") }
            Button(onClick = { viewModel.onPetEvent(PetEvent.UserRequestedWalk) }) { Text("Walk") }
            Button(onClick = { viewModel.onPetEvent(PetEvent.UserRequestedRun) }) { Text("Run") }
        }
    }
}
