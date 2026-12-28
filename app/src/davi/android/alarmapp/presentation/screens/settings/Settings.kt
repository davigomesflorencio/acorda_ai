package davi.android.alarmapp.presentation.screens.settings

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.FileText
import com.adamglin.phosphoricons.regular.GithubLogo
import com.adamglin.phosphoricons.regular.Globe
import com.adamglin.phosphoricons.regular.Info
import com.adamglin.phosphoricons.regular.Package
import com.adamglin.phosphoricons.regular.ShieldCheck
import com.adamglin.phosphoricons.regular.Star
import com.adamglin.phosphoricons.regular.Translate
import davi.android.alarmapp.R
import davi.android.alarmapp.presentation.navigation.RouteAbout
import davi.android.alarmapp.presentation.navigation.RouteLanguage
import davi.android.alarmapp.presentation.navigation.RoutePrivacyPolicy
import davi.android.alarmapp.presentation.navigation.RouteTermsOfUse

@Composable
fun Settings(
    backStack: SnapshotStateList<Any>
) {
    val context = LocalContext.current
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    val appVersion = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            ).versionName
        }.getOrNull().orEmpty().ifBlank { "1.6.3" }
    }

    ScreenScaffold(
        scrollState = columnState
    ) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            with(transformationSpec) {
                                applyContentTransformation(scrollProgress)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(R.drawable.ic_logo),
                        contentDescription = "Image",
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            item {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec)
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding
                        ),
                    transformation = SurfaceTransformation(transformationSpec)
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.Info,
                    iconDescription = "Config",
                    label = stringResource(R.string.about_title),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = { backStack.add(RouteAbout) }
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.Translate,
                    iconDescription = null,
                    label = stringResource(R.string.language),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = { backStack.add(RouteLanguage) }
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.FileText,
                    iconDescription = "Icon terms of use",
                    label = stringResource(R.string.terms_of_use),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = { backStack.add(RouteTermsOfUse) }
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.ShieldCheck,
                    iconDescription = "Icon privacy policy",
                    label = stringResource(R.string.privacy_policy),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = { backStack.add(RoutePrivacyPolicy) }
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.Package,
                    iconDescription = "App version",
                    label = stringResource(R.string.app_version, appVersion),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = {}
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.Star,
                    iconDescription = "Rate app",
                    label = stringResource(R.string.rate_app),
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = {
                        val uri = ("market://details?id=" + context.packageName).toUri()
                        val goToMarket = Intent(Intent.ACTION_VIEW, uri).apply {
                            addFlags(
                                Intent.FLAG_ACTIVITY_NO_HISTORY or
                                    Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                            )
                        }
                        try {
                            context.startActivity(goToMarket)
                        } catch (e: Exception) {
                            val browserIntent = Intent(
                                Intent.ACTION_VIEW,
                                ("http://play.google.com/store/apps/details?id=" + context.packageName).toUri()
                            )
                            context.startActivity(browserIntent)
                        }
                    }
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.GithubLogo,
                    iconDescription = "Icon Github",
                    label = stringResource(R.string.github_title),
                    secondaryLabel = stringResource(R.string.github),
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = {}
                )
            }
            item {
                SettingsButton(
                    icon = PhosphorIcons.Regular.Globe,
                    iconDescription = "Icon Portfolio",
                    label = stringResource(R.string.portfolio_title),
                    secondaryLabel = stringResource(R.string.portfolio).replace(".com.br", "\n.com.br"),
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    transformationSpec = transformationSpec,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun TransformingLazyColumnItemScope.SettingsButton(
    icon: ImageVector,
    iconDescription: String?,
    label: String,
    secondaryLabel: String? = null,
    containerColor: androidx.compose.ui.graphics.Color,
    transformationSpec: TransformationSpec,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .transformedHeight(this, transformationSpec)
            .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding),
        transformation = SurfaceTransformation(transformationSpec),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = iconDescription,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
        },
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        secondaryLabel = secondaryLabel?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyExtraSmall,
                    maxLines = 2
                )
            }
        }
    )
}
