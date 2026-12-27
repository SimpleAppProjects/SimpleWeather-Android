package com.thewizrd.extras.premium.ui

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.concurrent.futures.await
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.CompactButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.thewizrd.extras.premium.OfferItemViewModel
import com.thewizrd.extras.premium.PremiumUiState
import com.thewizrd.extras.premium.PremiumViewModel
import com.thewizrd.shared_resources.store.PlayStoreUtils.PLAY_STORE_SUBSCRIPTION_URL
import com.thewizrd.simpleweather.ui.components.ConfirmationOverlay
import com.thewizrd.simpleweather.ui.components.LoadingContent
import com.thewizrd.simpleweather.ui.theme.PremiumAppTheme
import com.thewizrd.simpleweather.ui.theme.findActivity
import com.thewizrd.simpleweather.viewmodels.ConfirmationViewModel
import kotlinx.coroutines.launch
import com.thewizrd.extras.R as extrasRes
import com.thewizrd.shared_resources.R as sharedRes

@Composable
fun PremiumScreen(
    modifier: Modifier = Modifier
) {
    val activity = LocalActivity.current ?: LocalContext.current.findActivity()
    val coroutineScope = rememberCoroutineScope()
    val remoteActivityHelper = remember(activity) {
        RemoteActivityHelper(activity)
    }

    val scrollState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    val premiumViewModel = viewModel<PremiumViewModel>()
    val uiState by premiumViewModel.uiState.collectAsState()

    val confirmationViewModel = viewModel<ConfirmationViewModel>()
    val confirmationData by confirmationViewModel.confirmationEventsFlow.collectAsState()

    PremiumAppTheme {
        AppScaffold(modifier = modifier) {
            ScreenScaffold(scrollState = scrollState) { contentPadding ->
                LoadingContent(loading = uiState.isLoading) {
                    PremiumScreen(
                        scrollState = scrollState,
                        transformationSpec = transformationSpec,
                        uiState = uiState,
                        contentPadding = contentPadding,
                        offerSelected = {
                            premiumViewModel.onOfferSelected(activity, it)
                        },
                        onRestoreClicked = {
                            premiumViewModel.restorePurchases()
                        },
                        onManageSubsClicked = {
                            coroutineScope.launch {
                                val success = runCatching {
                                    val i = Intent(Intent.ACTION_VIEW)
                                        .addCategory(Intent.CATEGORY_BROWSABLE)
                                        .setData(PLAY_STORE_SUBSCRIPTION_URL.toUri())

                                    remoteActivityHelper.startRemoteActivity(i).await()
                                    true
                                }.getOrDefault(false)

                                if (success) {
                                    confirmationViewModel.showOpenOnPhone()
                                } else {
                                    confirmationViewModel.showFailure()
                                }
                            }
                        }
                    )
                }
            }
        }

        ConfirmationOverlay(
            confirmationData = confirmationData,
            onTimeout = { confirmationViewModel.clearFlow() },
        )
    }
}

@Composable
private fun PremiumScreen(
    uiState: PremiumUiState,
    scrollState: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
    transformationSpec: TransformationSpec = rememberTransformationSpec(),
    contentPadding: PaddingValues = PaddingValues(),
    offerSelected: ((OfferItemViewModel) -> Unit) = {},
    onRestoreClicked: (() -> Unit) = {},
    onManageSubsClicked: (() -> Unit) = {},
) {
    var isProContentExpanded by remember { mutableStateOf(false) }
    var isPremiumContentExpanded by remember { mutableStateOf(true) }

    TransformingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = scrollState,
        contentPadding = contentPadding
    ) {
        if (uiState.isPremiumEnabled) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding,
                        )
                        .transformedHeight(this, transformationSpec)
                        .graphicsLayer {
                            with(transformationSpec) {
                                applyContainerTransformation(scrollProgress)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        painter = painterResource(extrasRes.drawable.ic_outline_thumb_up_24dp),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        text = stringResource(extrasRes.string.message_sub_thanksforsupport),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                            ListHeaderDefaults.minimumBottomListContentPadding,
                        )
                        .transformedHeight(this, transformationSpec)
                        .graphicsLayer {
                            with(transformationSpec) {
                                applyContainerTransformation(scrollProgress)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        painter = painterResource(extrasRes.drawable.ic_workspace_premium),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        text = stringResource(extrasRes.string.message_premium_prompt),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        if (!uiState.isPremiumEnabled) {
            if (!isPremiumContentExpanded) {
                item {
                    CompactButton(
                        modifier = Modifier
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        onClick = {
                            isPremiumContentExpanded = !isPremiumContentExpanded
                        },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        border = ButtonDefaults.outlinedButtonBorder(true),
                        contentPadding = PaddingValues(horizontal = CompactButtonDefaults.HorizontalPadding),
                        content = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                                    painter = painterResource(extrasRes.drawable.ic_workspace_premium),
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(text = stringResource(id = extrasRes.string.pref_title_premium))
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Icon(
                                    modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                                    painter = painterResource(sharedRes.drawable.ic_expand_more_white_24dp),
                                    contentDescription = null
                                )
                            }
                        }
                    )
                }
            } else {
                item {
                    ListSubHeader(
                        modifier = Modifier
                            .wrapContentWidth(unbounded = true)
                            .clickable {
                                isPremiumContentExpanded = !isPremiumContentExpanded
                            }
                            .minimumVerticalContentPadding(
                                ListHeaderDefaults.minimumTopListContentPadding,
                                ListHeaderDefaults.minimumBottomListContentPadding,
                            )
                            .transformedHeight(this, transformationSpec)
                            .animateItem(),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        transformation = SurfaceTransformation(transformationSpec),
                        icon = {
                            Icon(
                                painter = painterResource(extrasRes.drawable.ic_workspace_premium),
                                contentDescription = null
                            )
                        }
                    ) {
                        Text(text = stringResource(id = extrasRes.string.pref_title_premium))
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Icon(
                            painter = painterResource(sharedRes.drawable.ic_expand_less_white_24dp),
                            contentDescription = null
                        )
                    }
                }

                items(items = uiState.premiumFeatureItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CompactButtonDefaults.ContentPadding)
                            .transformedHeight(this, transformationSpec)
                            .graphicsLayer {
                                with(transformationSpec) {
                                    applyContainerTransformation(scrollProgress)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                            painter = painterResource(item.first),
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            text = stringResource(item.second),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = 0.5.sp,
                            style = MaterialTheme.typography.bodyExtraSmall,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(items = uiState.premiumOfferings) { offer ->
                    OutlinedButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        border = ButtonDefaults.outlinedButtonBorder(true, borderWidth = 4.dp),
                        onClick = {
                            offerSelected(offer)
                        },
                        label = { Text(text = offer.title) },
                        secondaryLabel = { Text(text = offer.price) },
                        icon = {
                            Icon(
                                painter = painterResource(extrasRes.drawable.ic_stars),
                                contentDescription = null
                            )
                        }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (!uiState.isProEnabled && uiState.showEntitlementToggle) {
            if (!isProContentExpanded) {
                item {
                    CompactButton(
                        modifier = Modifier
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        onClick = {
                            isProContentExpanded = !isProContentExpanded
                        },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        border = ButtonDefaults.outlinedButtonBorder(true),
                        contentPadding = PaddingValues(horizontal = CompactButtonDefaults.HorizontalPadding),
                        content = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                                    painter = painterResource(extrasRes.drawable.ic_star_24dp),
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(text = stringResource(id = extrasRes.string.entitlement_title_pro))
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Icon(
                                    modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                                    painter = painterResource(sharedRes.drawable.ic_expand_more_white_24dp),
                                    contentDescription = null
                                )
                            }
                        }
                    )
                }
            } else {
                item {
                    ListSubHeader(
                        modifier = Modifier
                            .wrapContentWidth(unbounded = true)
                            .clickable {
                                isProContentExpanded = !isProContentExpanded
                            }
                            .minimumVerticalContentPadding(
                                ListHeaderDefaults.minimumTopListContentPadding,
                                ListHeaderDefaults.minimumBottomListContentPadding,
                            )
                            .transformedHeight(this, transformationSpec)
                            .animateItem(),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        transformation = SurfaceTransformation(transformationSpec),
                        icon = {
                            Icon(
                                painter = painterResource(extrasRes.drawable.ic_star_24dp),
                                contentDescription = null
                            )
                        }
                    ) {
                        Text(text = stringResource(id = extrasRes.string.entitlement_title_pro))
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Icon(
                            painter = painterResource(sharedRes.drawable.ic_expand_less_white_24dp),
                            contentDescription = null
                        )
                    }
                }

                items(items = uiState.proFeatureItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CompactButtonDefaults.ContentPadding)
                            .transformedHeight(this, transformationSpec)
                            .graphicsLayer {
                                with(transformationSpec) {
                                    applyContainerTransformation(scrollProgress)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(CompactButtonDefaults.ExtraSmallIconSize),
                            painter = painterResource(item.first),
                            tint = MaterialTheme.colorScheme.primary,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        Text(
                            text = stringResource(item.second),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = 0.5.sp,
                            style = MaterialTheme.typography.bodyExtraSmall,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(items = uiState.proOfferings) { offer ->
                    OutlinedButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                        border = ButtonDefaults.outlinedButtonBorder(true, borderWidth = 4.dp),
                        onClick = {
                            offerSelected(offer)
                        },
                        label = { Text(text = offer.title) },
                        secondaryLabel = { Text(text = offer.price) },
                        icon = {
                            Icon(
                                painter = painterResource(extrasRes.drawable.ic_stars),
                                contentDescription = null
                            )
                        }
                    )
                }
            }
        } else if (uiState.isProEnabled && !uiState.isPremiumEnabled) {
            item {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        disabledIconColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = MaterialTheme.colorScheme.onSurface,
                        disabledSecondaryContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    icon = {
                        Icon(
                            painter = painterResource(extrasRes.drawable.ic_star_24dp),
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(extrasRes.string.entitlement_title_pro)
                        )
                    },
                    secondaryLabel = {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(extrasRes.string.message_sub_thanksforsupport)
                        )
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                onClick = onRestoreClicked,
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(extrasRes.string.label_restore),
                        textAlign = TextAlign.Center
                    )
                }
            )
        }

        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .transformedHeight(this, transformationSpec),
                transformation = SurfaceTransformation(transformationSpec),
                onClick = onManageSubsClicked,
                label = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(extrasRes.string.manage_subs),
                        textAlign = TextAlign.Center
                    )
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(ListHeaderDefaults.minimumBottomListContentPadding))
        }
    }
}