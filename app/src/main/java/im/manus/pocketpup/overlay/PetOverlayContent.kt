package im.manus.pocketpup.overlay

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import im.manus.pocketpup.domain.model.PetEvent
import im.manus.pocketpup.domain.model.PetState

@Composable
fun PetOverlayContent(
    viewModel: PetOverlayViewModel = hiltViewModel()
) {
    val petState by viewModel.petState.collectAsState()
    val position by viewModel.position.collectAsState()
    
    Box(
        modifier = Modifier
            .size(100.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { viewModel.onEvent(PetEvent.UserTapped) }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    viewModel.updatePosition(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        // Pet representation
        val imageRes = when (petState) {
            PetState.SLEEPING -> im.manus.pocketpup.R.drawable.ic_dog_sleep
            PetState.HAPPY, PetState.GREETING -> im.manus.pocketpup.R.drawable.ic_dog_happy
            else -> im.manus.pocketpup.R.drawable.ic_dog
        }
        
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Pocket Pup",
            modifier = Modifier.size(80.dp)
        )
    }
}
