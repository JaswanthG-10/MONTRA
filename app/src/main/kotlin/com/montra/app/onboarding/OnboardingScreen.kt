package com.montra.app.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.montra.app.core.designsystem.components.OnboardingBotanicalFrame
import com.montra.app.core.designsystem.components.OnboardingTargetArtwork
import com.montra.app.core.designsystem.components.WelcomeSceneryArtwork
import com.montra.app.core.designsystem.icons.MontraIcons
import com.montra.app.core.designsystem.icons.MontraLeafMark
import com.montra.app.core.designsystem.theme.MontraAccents
import com.montra.app.core.designsystem.theme.MontraColors
import com.montra.app.core.designsystem.theme.MontraPlusJakartaSans
import com.montra.app.core.designsystem.theme.MontraSpacing
import com.montra.app.core.domain.model.TimeOfDayGroup
import com.montra.app.core.ui.LocalStrings
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Page 1: Automatic Welcome screen shown on every fresh app launch for ~2.4 seconds
 * before routing either to the Name step, Target step, or existing Main Dashboard.
 */
@Composable
fun WelcomeScreen(
    isSettingsLoaded: Boolean,
    onWelcomeComplete: () -> Unit
) {
    val s = LocalStrings.current
    val loadedState = rememberUpdatedState(isSettingsLoaded)
    val latestOnComplete = rememberUpdatedState(onWelcomeComplete)
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas

    LaunchedEffect(Unit) {
        val minDisplayDelay = async { delay(2400L) }
        val settingsReady = async {
            snapshotFlow { loadedState.value }.first { it }
        }
        minDisplayDelay.await()
        settingsReady.await()
        latestOnComplete.value()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingBotanicalFrame(
            darkTheme = !isLight,
            modifier = Modifier.fillMaxSize()
        )

        WelcomeSceneryArtwork(
            darkTheme = !isLight,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.56f)
                .align(Alignment.BottomCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = MontraSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(52.dp))
            MontraBrandHeader()
            Spacer(Modifier.height(26.dp))
            Text(
                text = s.welcomeTaglineHeadline,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MontraPlusJakartaSans,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = s.welcomeTaglineSubtitle,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(1f))
            OnboardingStepDots(activeStep = 0)
            Spacer(Modifier.height(22.dp))
        }
    }
}

/**
 * Page 2: First-time name entry screen ("What's your name?").
 */
@Composable
fun OnboardingNameScreen(
    initialName: String,
    isSaving: Boolean,
    onSubmitName: (String) -> Unit
) {
    val s = LocalStrings.current
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
    var name by remember(initialName) {
        mutableStateOf(if (initialName == "Friend") "" else initialName)
    }
    var showError by remember { mutableStateOf(false) }

    fun attemptSubmit() {
        val trimmed = name.trim()
        if (trimmed.isBlank()) {
            showError = true
        } else if (!isSaving) {
            onSubmitName(trimmed)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingBotanicalFrame(
            darkTheme = !isLight,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MontraSpacing.lg, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(28.dp))
                MontraBrandHeader()
                Spacer(Modifier.height(28.dp))

                Text(
                    text = s.onboardingAskNameTitle,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = MontraPlusJakartaSans,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.onboardingAskNameSubtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Golden subtle organic brush underline
                Canvas(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(width = 112.dp, height = 8.dp)
                ) {
                    val stroke = Path().apply {
                        moveTo(0f, size.height * 0.7f)
                        quadraticTo(size.width * 0.5f, 0f, size.width, size.height * 0.65f)
                    }
                    drawPath(
                        stroke,
                        color = MontraColors.HoneyGold.copy(alpha = 0.85f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                }

                Spacer(Modifier.height(34.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (isLight) Color.White else MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    border = if (showError) BorderStroke(1.5.dp, MontraColors.SlipRose)
                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = name,
                        onValueChange = { next ->
                            name = next.take(36)
                            if (showError && next.isNotBlank()) showError = false
                        },
                        placeholder = {
                            Text(
                                text = s.onboardingEnterNameHint,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { attemptSubmit() }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                if (showError) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.onboardingNameRequiredError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MontraColors.SlipRose,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Button(
                    onClick = ::attemptSubmit,
                    enabled = name.isNotBlank() && !isSaving,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = if (isLight) Color(0xFFDCE5DE) else MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = if (isLight) Color(0xFF566A60) else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    Text(
                        text = s.nextBtn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                OnboardingStepDots(activeStep = 1)
            }
        }
    }
}

private data class OnboardingTargetOption(
    val key: String,
    val label: String
)

/**
 * Page 3: Multi-select user preference targets ("What's your target?").
 * Collects preferences only and then launches the existing main dashboard.
 */
@Composable
fun OnboardingTargetScreen(
    initialTargets: Set<String>,
    isSaving: Boolean,
    onBack: (() -> Unit)?,
    onCompleteTargets: (Set<String>) -> Unit
) {
    val s = LocalStrings.current
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
    var selectedTargets by remember(initialTargets) { mutableStateOf(initialTargets) }
    var showHint by remember { mutableStateOf(false) }

    val options = remember(s) {
        listOf(
            OnboardingTargetOption("productive", s.targetBeMoreProductive),
            OnboardingTargetOption("healthy", s.targetBuildHealthyHabits),
            OnboardingTargetOption("money", s.targetSaveMoney),
            OnboardingTargetOption("stress", s.targetReduceStress),
            OnboardingTargetOption("fit", s.targetStayFit),
            OnboardingTargetOption("self_improvement", s.targetSelfImprovement)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingBotanicalFrame(
            darkTheme = !isLight,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MontraSpacing.md, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isLight) Color(0xFFE3ECE4)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = s.back,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    MontraBrandHeader(modifier = Modifier.align(Alignment.Center))
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = s.onboardingAskTargetTitle,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = MontraPlusJakartaSans,
                        fontSize = 29.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.onboardingAskTargetSubtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { option ->
                                val isSelected = option.key in selectedTargets
                                TargetChoiceCard(
                                    option = option,
                                    isSelected = isSelected,
                                    isLight = isLight,
                                    onClick = {
                                        showHint = false
                                        selectedTargets = if (isSelected) {
                                            selectedTargets - option.key
                                        } else {
                                            selectedTargets + option.key
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (showHint && selectedTargets.isEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = s.onboardingTargetRequiredHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MontraColors.SlipRose,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Button(
                    onClick = {
                        if (selectedTargets.isEmpty()) {
                            showHint = true
                        } else if (!isSaving) {
                            onCompleteTargets(selectedTargets)
                        }
                    },
                    enabled = selectedTargets.isNotEmpty() && !isSaving,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = if (isLight) Color(0xFFDCE5DE) else MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = if (isLight) Color(0xFF566A60) else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    Text(
                        text = s.letsGoBtn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                OnboardingStepDots(activeStep = 2)
            }
        }
    }
}

private data class OnboardingGoalOption(
    val key: String,
    val label: String,
    val iconKey: String,
    val colorToken: String,
    val timeOfDay: TimeOfDayGroup
)

private const val MAX_ONBOARDING_GOALS = 5

/**
 * Page 4: Multi-task selection screen ("Select your daily goals.")
 * Lets new users choose 1 to 5 starter daily habits before entering the Main Dashboard.
 */
@Composable
fun OnboardingGoalsScreen(
    isSaving: Boolean,
    onBack: (() -> Unit)?,
    onCompleteGoals: (Set<String>) -> Unit
) {
    val s = LocalStrings.current
    val isLight = MaterialTheme.colorScheme.background == MontraColors.IvoryCanvas
    var selectedGoals by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showHint by remember { mutableStateOf(false) }

    val options = remember(s) {
        listOf(
            OnboardingGoalOption("exercise", s.goalExercise, "run", "terracotta", TimeOfDayGroup.MORNING),
            OnboardingGoalOption("read_books", s.goalReadBooks, "book", "amber_sand", TimeOfDayGroup.EVENING),
            OnboardingGoalOption("drink_water", s.goalDrinkWater, "water", "water", TimeOfDayGroup.MORNING),
            OnboardingGoalOption("learn_new", s.goalLearnNew, "compass", "indigo_mist", TimeOfDayGroup.AFTERNOON),
            OnboardingGoalOption("meditate", s.goalMeditate, "lotus", "sage_teal", TimeOfDayGroup.MORNING),
            OnboardingGoalOption("track_expenses", s.goalTrackExpenses, "journal", "olive", TimeOfDayGroup.EVENING),
            OnboardingGoalOption("complete_daily_tasks", s.goalCompleteDailyTasks, "spark", "eucalyptus", TimeOfDayGroup.AFTERNOON),
            OnboardingGoalOption("improve_sleep", s.goalImproveSleep, "moon", "indigo_mist", TimeOfDayGroup.EVENING)
        )
    }

    val limitReached = selectedGoals.size >= MAX_ONBOARDING_GOALS

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OnboardingBotanicalFrame(
            darkTheme = !isLight,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MontraSpacing.md, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isLight) Color(0xFFE3ECE4)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = s.back,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    MontraBrandHeader(modifier = Modifier.align(Alignment.Center))
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = s.onboardingDailyGoalsTitle,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = MontraPlusJakartaSans,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.onboardingDailyGoalsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(MontraSpacing.pillCorner),
                    color = if (limitReached) {
                        if (isLight) MontraColors.WashLavender else MaterialTheme.colorScheme.secondaryContainer
                    } else if (selectedGoals.isNotEmpty()) {
                        if (isLight) MontraColors.SoftMintCompleted else MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(
                        1.dp,
                        if (limitReached) MontraColors.LavenderAccent.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    )
                ) {
                    Text(
                        text = s.onboardingGoalsSelectedFormat.format(selectedGoals.size, MAX_ONBOARDING_GOALS),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (limitReached) MontraColors.LavenderAccent else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                if (limitReached) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = s.onboardingGoalsMaxHint.format(MAX_ONBOARDING_GOALS),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        val isSelected = option.key in selectedGoals
                        val isEnabled = isSelected || !limitReached
                        val palette = MontraAccents.habitIconPalette(option.iconKey, option.colorToken)
                        Surface(
                            onClick = {
                                if (!isEnabled) return@Surface
                                showHint = false
                                selectedGoals = if (isSelected) {
                                    selectedGoals - option.key
                                } else if (selectedGoals.size < MAX_ONBOARDING_GOALS) {
                                    selectedGoals + option.key
                                } else {
                                    selectedGoals
                                }
                            },
                            enabled = isEnabled,
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                isSelected && isLight -> MontraColors.SoftMintCompleted.copy(alpha = 0.72f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = if (isSelected) {
                                BorderStroke(1.6.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (isEnabled) 1f else 0.48f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(palette.containerColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = MontraIcons.resolve(option.iconKey),
                                        contentDescription = null,
                                        tint = palette.iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = s.timeOfDayLabel(option.timeOfDay.name),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .border(
                                            width = 1.6.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (showHint && selectedGoals.isEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = s.onboardingGoalsRequiredHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MontraColors.SlipRose,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Button(
                    onClick = {
                        if (selectedGoals.isEmpty()) {
                            showHint = true
                        } else if (!isSaving) {
                            onCompleteGoals(selectedGoals)
                        }
                    },
                    enabled = selectedGoals.isNotEmpty() && !isSaving,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = if (isLight) Color(0xFFDCE5DE) else MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = if (isLight) Color(0xFF566A60) else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    Text(
                        text = s.continueBtn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                OnboardingStepDots(activeStep = 3)
            }
        }
    }
}

@Composable
private fun TargetChoiceCard(
    option: OnboardingTargetOption,
    isSelected: Boolean,
    isLight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        isSelected && isLight -> Color(0xFFF1FAF4)
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        isLight -> Color.White
        else -> MaterialTheme.colorScheme.surface
    }
    val border = if (isSelected) {
        BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = border,
        shadowElevation = if (isSelected) 3.dp else 1.5.dp,
        modifier = modifier.heightIn(min = 128.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        width = 1.6.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OnboardingTargetArtwork(
                    targetKey = option.key,
                    modifier = Modifier.size(54.dp)
                )
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 17.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MontraBrandHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MontraLeafMark(size = 42.dp)
        Text(
            text = LocalStrings.current.appName.uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MontraPlusJakartaSans,
                fontSize = 19.sp,
                letterSpacing = 2.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun OnboardingStepDots(
    activeStep: Int,
    totalSteps: Int = 4
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val isActive = index == activeStep
            Box(
                modifier = Modifier
                    .size(if (isActive) 9.dp else 7.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )
            )
        }
    }
}
