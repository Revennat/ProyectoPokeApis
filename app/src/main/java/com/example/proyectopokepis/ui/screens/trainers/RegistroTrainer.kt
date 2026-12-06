package com.example.proyectopokepis.ui.screens.trainers

import android.view.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyectopokepis.ui.ViewModel.RegisterViewModel
import com.example.proyectopokepis.ui.navigation.Navigator


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(modifier: Modifier = Modifier, onBack: () -> Unit, onRegistered: () -> Unit, viewModel: RegisterViewModel = viewModel()){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var visible by remember { mutableStateOf(false) }
    val regionesEjemplo = listOf("Kanto", "Johto", "Hoenn", "Sinnoh", "Unova", "Kalos", "Alola", "Paldea")

    val textoAnotado = remember {
        buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    color = Color(0xFF5A4A45),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )
            ) {
                append("¿Ya tienes cuenta? ")
            }

            withLink(
                link = LinkAnnotation.Clickable(
                    tag = "iniciar_sesion",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color(0xFFC62828),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline // opcional, quítalo si lo quieres sin subrayado
                        )
                    ),
                    linkInteractionListener = {
                        onBack()
                    }
                )
            ) {
                append("Inicia sesión")
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFFFDF6F6),
        contentWindowInsets = WindowInsets(0)
    ) { paddingValues ->
        Column(
            modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            Column(modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp)) {
                TopAppBar(
                    title = { Text("Crear Cuenta") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Regresar"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFFDF6F5),
                        titleContentColor = Color.Black,
                        actionIconContentColor = Color.Black
                    )
                )
                Text("Paso Unico Todos los campos son obligatorios", fontSize = 14.sp, textAlign = TextAlign.Start, color = Color.DarkGray)
            }
            Column(
                modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CampoFormulario(
                    value = uiState.name,
                    onValueChange = {viewModel.onNameChange(it)},
                    label = "Nombre",
                    leadingIcon = Icons.Rounded.Person,
                    errorMessage = if ("name" in uiState.email) "Campo incorrecto, checalo" else null
                )

                CampoFormulario(
                    value = uiState.email,
                    onValueChange = {viewModel.onEmailChange(it)},
                    label = "Email",
                    leadingIcon = Icons.Rounded.Email,
                    errorMessage = if ("email" in uiState.email) "Campo incorrecto, checalo" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                CampoRegion(
                    regionSeleccionada = uiState.region,
                    onRegionChange = { viewModel.onRegionChange(it) },
                    regiones = regionesEjemplo,
                    errorMessage = if ("region" in uiState.email) "Campo incorrecto, checalo" else null
                )

                CampoFormulario(
                    value = uiState.password,
                    onValueChange = {viewModel.onPasswordChange(it)},
                    label = "Contrasena",
                    leadingIcon = Icons.Rounded.Lock,
                    errorMessage = if ("password" in uiState.email) "Campo incorrecto, checalo" else null,
                    helperText = "8 caracteres minimo",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Mostrar u ocultar contraseña",
                                tint = Color(0xFF5A4A45)
                            )
                        }
                    }
                )
                CampoFormulario(
                    value = uiState.password_confirmation,
                    onValueChange = {viewModel.onPasswordConfirmationChange(it)},
                    label = "Confirmar contraseña",
                    leadingIcon = Icons.Rounded.Lock,
                    errorMessage = if ("password" in uiState.email) "Campo incorrecto, checalo" else null,
                    visualTransformation = PasswordVisualTransformation(),
                    trailingIcon = {
                        if (false) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Coincide",
                                tint = Color(0xFF2E7D32)
                            )
                        }
                    }
                )

            }
            Column(
                modifier.fillMaxWidth().padding(top = 16.dp, start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        viewModel.register()
                        onRegistered() },
                    modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonColors(
                        Color(0xFFD62828),
                        Color.White,
                        Color(0xFFD62828),
                        Color(0xFFFDF6F6)
                    )
                ) {
                    Text(if (!uiState.isRegistered) "Crear Cuenta" else "Creando Cuenta...", fontSize = 18.sp, fontWeight = FontWeight.Bold )
                }
                Text(
                    textoAnotado,
                    textAlign =  TextAlign.Center,
                    modifier = modifier.fillMaxWidth()
                )
            }
        }
    }

}


@Composable
fun CampoFormulario(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    helperText: String? = null,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val isError = errorMessage != null
    val rojoError = Color(0xFFD62828)
    val fondoClaro = Color(0xFFFDF6F6)
    val textoOscuro = Color(0xFF2B2422)
    val iconoGrisOscuro = Color(0xFF5A4A45)
    val bordeNormal = Color(0xFF8C7E7A)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        readOnly = readOnly,
        isError = isError,
        label = { Text(label) },
        leadingIcon = {
            Icon(imageVector = leadingIcon, contentDescription = null)
        },
        trailingIcon = {
            when {
                isError -> Icon(
                    imageVector = Icons.Rounded.Error,
                    contentDescription = "Error"
                )
                trailingIcon != null -> trailingIcon()
            }
        },
        supportingText = {
            val textoInferior = errorMessage ?: helperText
            if (textoInferior != null) {
                Text(text = textoInferior, fontSize = 13.sp)
            }
        },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = fondoClaro,
            unfocusedContainerColor = fondoClaro,
            errorContainerColor = fondoClaro,
            focusedTextColor = textoOscuro,
            unfocusedTextColor = textoOscuro,
            errorTextColor = textoOscuro,
            focusedBorderColor = textoOscuro,
            unfocusedBorderColor = bordeNormal,
            errorBorderColor = rojoError,
            focusedLabelColor = textoOscuro,
            unfocusedLabelColor = iconoGrisOscuro,
            errorLabelColor = rojoError,
            focusedLeadingIconColor = iconoGrisOscuro,
            unfocusedLeadingIconColor = iconoGrisOscuro,
            errorLeadingIconColor = iconoGrisOscuro,
            errorTrailingIconColor = rojoError,
            errorSupportingTextColor = rojoError
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoRegion(
    regionSeleccionada: String,
    onRegionChange: (String) -> Unit,
    regiones: List<String>,
    modifier: Modifier = Modifier,
    label: String = "Región",
    errorMessage: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val isError = errorMessage != null
    val iconoGrisOscuro = Color(0xFF5A4A45)
    val rojoError = Color(0xFFD62828)
    val fondoClaro = Color(0xFFFDF6F6)
    val textoOscuro = Color(0xFF2B2422)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        CampoFormulario(
            value = regionSeleccionada,
            onValueChange = {},
            label = label,
            leadingIcon = Icons.Rounded.LocationOn,
            errorMessage = errorMessage,
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded,
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = fondoClaro
        ) {
            regiones.forEach { region ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = region,
                            color = textoOscuro
                        )
                    },
                    onClick = {
                        onRegionChange(region)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
