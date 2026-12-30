package com.example.mova_projectfinal.screen.editprofile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mova_projectfinal.screen.components.InitialsAvatar
import com.example.mova_projectfinal.screen.components.MovaDropdown
import com.example.mova_projectfinal.screen.components.MovaTextField
import com.example.mova_projectfinal.screen.components.PrimaryButton
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaSurface
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                EditProfileContract.Effect.NavigateBack -> onNavigateBack()
                is EditProfileContract.Effect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Üst panel
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.onIntent(EditProfileContract.Intent.BackClicked) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Edit Profile",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MovaRed)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))

                InitialsAvatar(
                    name = state.avatarName,
                    modifier = Modifier.size(100.dp),
                    fontSize = 40.sp
                )

                Spacer(Modifier.height(24.dp))

                MovaTextField(
                    value = state.fullName,
                    onValueChange = {
                        viewModel.onIntent(EditProfileContract.Intent.FullNameChanged(it))
                    },
                    placeholder = "Full Name",
                    leadingIcon = Icons.Default.Person,
                    errorText = state.fullNameError
                )

                Spacer(Modifier.height(16.dp))

                MovaTextField(
                    value = state.nickname,
                    onValueChange = {
                        viewModel.onIntent(EditProfileContract.Intent.NicknameChanged(it))
                    },
                    placeholder = "Nickname",
                    leadingIcon = Icons.Default.Person,
                    errorText = state.nicknameError
                )

                Spacer(Modifier.height(16.dp))

                // Email Firebase hesabındandır, dəyişdirilmir
                ReadOnlyField(text = state.email, leadingIcon = Icons.Default.Email)

                Spacer(Modifier.height(16.dp))

                MovaTextField(
                    value = state.phone,
                    onValueChange = {
                        viewModel.onIntent(EditProfileContract.Intent.PhoneChanged(it))
                    },
                    placeholder = "Phone Number",
                    leadingIcon = Icons.Default.Phone,
                    errorText = state.phoneError,
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                )

                Spacer(Modifier.height(16.dp))

                MovaDropdown(
                    selected = state.gender,
                    placeholder = "Gender",
                    options = EditProfileContract.State.genders,
                    onSelected = {
                        viewModel.onIntent(EditProfileContract.Intent.GenderSelected(it))
                    }
                )

                Spacer(Modifier.height(16.dp))

                MovaDropdown(
                    selected = state.country,
                    placeholder = "Country",
                    options = EditProfileContract.State.countries,
                    onSelected = {
                        viewModel.onIntent(EditProfileContract.Intent.CountrySelected(it))
                    }
                )

                Spacer(Modifier.height(24.dp))
            }

            PrimaryButton(
                text = "Update",
                isLoading = state.isSaving,
                onClick = { viewModel.onIntent(EditProfileContract.Intent.UpdateClicked) },
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun ReadOnlyField(
    text: String,
    leadingIcon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MovaSurface)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(leadingIcon, contentDescription = null, tint = MovaTextSecondary)
        Spacer(Modifier.width(16.dp))
        Text(text = text, color = MovaTextSecondary, fontSize = 14.sp)
    }
}