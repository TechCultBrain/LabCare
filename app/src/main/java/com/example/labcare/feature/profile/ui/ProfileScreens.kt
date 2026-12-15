package com.example.labcare.feature.profile.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.labcare.R
import coil3.compose.AsyncImage
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.example.labcare.data.catalog.UserProfileEntity
import com.example.labcare.ui.components.LabCareButton
import org.koin.androidx.compose.koinViewModel
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    onAddress: () -> Unit,
    onPrivacy: () -> Unit,
    onAbout: () -> Unit,
    onHelp: () -> Unit,
    onNotifications: () -> Unit,
    onAdmin: () -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val uploadError by viewModel.uploadError.collectAsStateWithLifecycle()
    val isUploadingImage by viewModel.isUploadingImage.collectAsStateWithLifecycle()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.uploadProfileImage(uri)
    }
    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.refreshAdminRole()
    }
    var editing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "My Profile",
            subtitle = "Personal details",
            leadingIcon = painterResource(R.drawable.user_profile_svgrepo_com),
            leadingIconDescription = "My Profile"
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                ,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = profile?.profileImageUrl?.takeIf(String::isNotBlank),
                    contentDescription = "Profile photo. Tap to change",
                    placeholder = painterResource(R.drawable.ic_avatar_plc),
                    error = painterResource(R.drawable.ic_avatar_plc),
                    fallback = painterResource(R.drawable.ic_avatar_plc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isUploadingImage) { photoPicker.launch("image/*") }
                )
                TextButton(
                    onClick = { photoPicker.launch("image/*") },
                    enabled = !isUploadingImage
                ) { Text(if (isUploadingImage) "Uploading photo…" else "Change photo") }
                uploadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text(
                    profile?.name?.takeIf(String::isNotBlank) ?: "Your Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    profile?.lastActivity?.takeIf(String::isNotBlank)?.let { "Last activity: $it" }
                        ?: "Add your details to complete your profile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Bio Details",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        )
                        TextButton(
                            onClick = { editing = true },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Edit")
                        }
                    }
                    ProfileDetail("Age", profile?.age)
                    ProfileDetail("Gender", profile?.gender)
                    ProfileDetail("Blood Group", profile?.bloodGroup)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileDetail("Height", profile?.height, Modifier.weight(1f))
                        ProfileDetail("Weight", profile?.weight, Modifier.weight(1f))
                    }
                }
            }

            if (profile?.isAdmin == true) {
                ProfileMenuRow(
                    title = "Admin Dashboard",
                    icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    onClick = onAdmin
                )
            }
            ProfileMenuRow(
                title = "Address Settings",
                icon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                onClick = onAddress
            )
            ProfileMenuRow(
                title = "Privacy Settings",
                icon = { Icon(Icons.Filled.PrivacyTip, contentDescription = null) },
                onClick = onPrivacy
            )
            ProfileMenuRow(
                title = "About LabCare",
                icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                onClick = onAbout
            )
            ProfileMenuRow(
                title = "Help & Support",
                icon = { Icon(Icons.Filled.SupportAgent, contentDescription = null) },
                onClick = onHelp
            )
            ProfileMenuRow(
                title = "Log Out",
                icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                onClick = { viewModel.signOut() }
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (editing && profile != null) {
        EditProfileDialog(
            profile = requireNotNull(profile),
            onDismiss = { editing = false },
            onSave = { updatedProfile ->
                viewModel.saveProfile(updatedProfile.copy(lastActivity = "Updated just now"))
                editing = false
            }
        )
    }
}

@Composable
private fun ProfileDetail(label: String, value: String?, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$label: ",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            value?.takeIf(String::isNotBlank) ?: "Not set",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Open $title")
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var age by remember(profile) {
        mutableIntStateOf(profile.age.toSliderValue(default = 25, range = 1..100))
    }
    var gender by remember(profile) { mutableStateOf(profile.gender) }
    var bloodGroup by remember(profile) { mutableStateOf(profile.bloodGroup.normalizeBloodGroup()) }
    var height by remember(profile) {
        mutableIntStateOf(profile.height.toSliderValue(default = 170, range = 100..230))
    }
    var weight by remember(profile) {
        mutableIntStateOf(profile.weight.toSliderValue(default = 70, range = 20..250))
    }

    val genderOptions = listOf("Male", "Female", "Trans")
    val bloodGroupOptions = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit bio details", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Age",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$age years",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Slider(
                    value = age.toFloat(),
                    onValueChange = { age = it.roundToInt() },
                    valueRange = 1f..100f,
                    steps = 98,

                )

                Text("Gender", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    genderOptions.forEach { option ->
                        FilterChip(
                            selected = gender.equals(option, ignoreCase = true),
                            onClick = { gender = option },
                            label = { Text(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Blood group", style = MaterialTheme.typography.titleSmall)
                bloodGroupOptions.chunked(4).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowOptions.forEach { option ->
                            FilterChip(
                                selected = bloodGroup.equals(option, ignoreCase = true),
                                onClick = { bloodGroup = option },
                                label = { Text(option) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Height",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$height cm",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Slider(
                    value = height.toFloat(),
                    onValueChange = { height = it.roundToInt() },
                    valueRange = 100f..230f,
                    steps = 129
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Weight",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$weight kg",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Slider(
                    value = weight.toFloat(),
                    onValueChange = { weight = it.roundToInt() },
                    valueRange = 20f..250f,
                    steps = 228
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.trim(),
                            age = age.toString(),
                            gender = gender,
                            bloodGroup = bloodGroup,
                            height = "$height cm",
                            weight = "$weight kg"
                        )
                    )
                }
            ) {
                Text("Save details")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun String.toSliderValue(default: Int, range: IntRange): Int {
    val value = filter(Char::isDigit).toIntOrNull() ?: return default
    return value.takeIf(range::contains) ?: default
}

private fun String.normalizeBloodGroup(): String {
    val value = trim()
    return if (value.endsWith("ve", ignoreCase = true)) value.dropLast(2) else value
}

@Composable
fun SettingsScreen(onLogout: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("Manage your account preferences from your profile.")
        LabCareButton(onClick = onLogout) { Text("Log out") }
    }
}

@Composable
fun AddressSettingsScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val currentProfile = profile ?: UserProfileEntity()
    var phone by remember(profile) { mutableStateOf(currentProfile.phone.filter(Char::isDigit).take(10)) }
    var streetAddress by remember(profile) { mutableStateOf(currentProfile.streetAddress) }
    var city by remember(profile) { mutableStateOf(currentProfile.city) }
    var region by remember(profile) {
        mutableStateOf(currentProfile.region.ifBlank { "Tamil Nadu" })
    }
    var postalCode by remember(profile) { mutableStateOf(currentProfile.postalCode.filter(Char::isDigit).take(6)) }
    var locationNote by remember(profile) { mutableStateOf(currentProfile.locationNote) }
    var locationStatus by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }
    val phoneIsValid = phone.length == 10
    val tamilNaduDistricts = remember {
        listOf(
            "Ariyalur", "Chengalpattu", "Chennai", "Coimbatore", "Cuddalore",
            "Dharmapuri", "Dindigul", "Erode", "Kallakurichi", "Kancheepuram",
            "Kanniyakumari", "Karur", "Krishnagiri", "Madurai", "Mayiladuthurai",
            "Nagapattinam", "Namakkal", "Perambalur", "Pudukkottai",
            "Ramanathapuram", "Ranipet", "Salem", "Sivaganga", "Tenkasi",
            "Thanjavur", "Theni", "The Nilgiris", "Thoothukudi", "Tiruchirappalli",
            "Tirunelveli", "Tirupathur", "Tiruppur", "Tiruvallur",
            "Tiruvannamalai", "Tiruvarur", "Vellore", "Viluppuram", "Virudhunagar"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "Address Settings",
            subtitle = "Collection details",
            onBack = onBack
        )

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Add the address where you’d like your sample collected.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    phone = input.filter(Char::isDigit).take(10)
                    phoneTouched = true
                    saved = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("10-digit mobile number") },
                leadingIcon = { Text("+91", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = phoneTouched && !phoneIsValid,
                supportingText = {
                    Text(
                        if (phoneTouched && !phoneIsValid) "Enter all 10 digits"
                        else "Used by the collection team to reach you"
                    )
                },
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = streetAddress,
                onValueChange = { streetAddress = it; saved = false },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("House / street address") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = locationNote,
                onValueChange = { locationNote = it; saved = false },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Landmark / location details") },
                placeholder = { Text("Apartment, street landmark, or nearby place") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp)
            )
            Text(
                "Your approximate current location will be shared with Google Maps when you continue.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CurrentLocationPicker(
                onLocationPicked = {
                    locationNote = it
                    saved = false
                },
                onStatus = { locationStatus = it }
            )
            locationStatus?.let { status ->
                Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            AddressDropdownField(
                label = "City / District",
                value = city,
                options = tamilNaduDistricts,
                onSelect = { city = it; saved = false }
            )

            AddressDropdownField(
                label = "State",
                value = region,
                options = listOf("Tamil Nadu"),
                onSelect = { region = it; saved = false }
            )

            OutlinedTextField(
                value = postalCode,
                onValueChange = { input ->
                    postalCode = input.filter(Char::isDigit).take(6)
                    saved = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("PIN code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                viewModel.saveProfile(
                    currentProfile.copy(
                        phone = phone,
                        streetAddress = streetAddress,
                        city = city,
                        region = region,
                        postalCode = postalCode,
                        locationNote = locationNote
                    )
                )
                saved = true
                phoneTouched = true
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(54.dp),
            enabled = phoneIsValid,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (saved) "Address saved" else "Save address")
        }
    }
}

@Composable
private fun CurrentLocationPicker(
    onLocationPicked: (String) -> Unit,
    onStatus: (String) -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }
    var isLoading by remember { mutableStateOf(false) }

    fun fetchLocation(usePreciseLocation: Boolean) {
        isLoading = true
        val priority = if (usePreciseLocation) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        fusedLocationClient.getCurrentLocation(
            priority,
            CancellationTokenSource().token
        ).addOnSuccessListener { location: Location? ->
            isLoading = false
            if (location == null) {
                onStatus("Could not get a location fix. Turn on device location and try again.")
                return@addOnSuccessListener
            }

            val latitude = String.format(Locale.US, "%.5f", location.latitude)
            val longitude = String.format(Locale.US, "%.5f", location.longitude)
            onLocationPicked("Current location: $latitude, $longitude")
            onStatus("Location added to the form.")

            val mapUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
            val mapsIntent = Intent(Intent.ACTION_VIEW, mapUri)
                .setPackage("com.google.android.apps.maps")
            try {
                context.startActivity(mapsIntent)
            } catch (_: ActivityNotFoundException) {
                onStatus("Google Maps is not installed on this device.")
            }
        }.addOnFailureListener {
            isLoading = false
            onStatus("Could not get your location. Check location access and try again.")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val preciseGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val approximateGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (preciseGranted || approximateGranted) {
            fetchLocation(usePreciseLocation = preciseGranted)
        } else {
            onStatus("Allow location access to use this option.")
        }
    }

    OutlinedButton(
        onClick = {
            val preciseGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val approximateGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (preciseGranted || approximateGranted) {
                fetchLocation(usePreciseLocation = preciseGranted)
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isLoading,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp
            )
            Text("Getting current location…", modifier = Modifier.padding(start = 10.dp))
        } else {
            Icon(Icons.Filled.MyLocation, contentDescription = null)
            Text("Use current location", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun AddressDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        value.ifBlank { "Choose $label" },
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose $label")
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 360.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacySettingsScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val currentProfile = profile ?: UserProfileEntity()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "Privacy Settings",
            subtitle = "Personalize your app",
            onBack = onBack
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Preferences",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            PreferenceCard(
                title = "Health reminders",
                description = "Receive reminders related to your health and reports.",
                checked = currentProfile.healthRemindersEnabled,
                onCheckedChange = { enabled ->
                    viewModel.saveProfile(currentProfile.copy(healthRemindersEnabled = enabled))
                }
            )
            PreferenceCard(
                title = "Dark mode",
                description = if (currentProfile.darkModeEnabled) {
                    "Dark appearance is enabled."
                } else {
                    "Light appearance is enabled."
                },
                checked = currentProfile.darkModeEnabled,
                onCheckedChange = { enabled ->
                    viewModel.saveProfile(currentProfile.copy(darkModeEnabled = enabled))
                }
            )
            PreferenceCard(
                title = "Updates",
                description = "Receive LabCare service and booking updates.",
                checked = currentProfile.bookingUpdatesEnabled,
                onCheckedChange = { enabled ->
                    viewModel.saveProfile(currentProfile.copy(bookingUpdatesEnabled = enabled))
                }
            )
        }
    }
}

@Composable
private fun PreferenceCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(checked = checked, onCheckedChange = onCheckedChange)
            }
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, end = 48.dp)
            )
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onHelp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            ,

    ) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "About LabCare",
            subtitle = "Care that keeps you informed",
            onBack = onBack
        )
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo),
                        contentDescription = "LabCare logo",
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        "Your health, organized.",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "LabCare makes it easier to discover tests and packages, keep track of bookings, and find your health information in one place.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Text(
                "What you can do",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            AboutFeatureCard(
                title = "Explore care options",
                description = "Browse laboratory tests and curated packages to find services that fit your needs."
            )
            AboutFeatureCard(
                title = "Stay on top of bookings",
                description = "Review your selected tests, bookings, and updates from the LabCare app."
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Here to help",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Need help finding a test or managing a booking? Visit Help & Support for quick guidance.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = onHelp) { Text("Open Help & Support") }
                }
            }
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())

    ) {
        com.example.labcare.ui.components.LabCareHeader(
            title = "Help & Support",
            subtitle = "Helpful answers for using LabCare",
            onBack = onBack
        )
        Column(modifier =Modifier  .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "How can we help?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Find a quick guide below for common tasks in the app.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Text(
                "Common questions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            HelpTopic(
                title = "How do I find a test or package?",
                description = "Open the Tests or Packages list from Home, then use search to find a specific option. Open an item to review its details."
            )
            HelpTopic(
                title = "Where can I review my selection?",
                description = "Open Cart from the bottom navigation to review tests you have added before continuing."
            )
            HelpTopic(
                title = "How do I update my profile or address?",
                description = "Open Profile and choose Bio Details, Address Settings, or Privacy Settings to update your saved information and preferences."
            )
            HelpTopic(
                title = "How do I get back to the previous page?",
                description = "Use the chevron in the top bar or your device's back gesture."
            )
            Text(
                "For booking-specific assistance, keep your booking details handy when contacting your care provider.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutFeatureCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HelpTopic(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
