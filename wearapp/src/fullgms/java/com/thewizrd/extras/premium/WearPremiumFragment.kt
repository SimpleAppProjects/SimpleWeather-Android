package com.thewizrd.extras.premium

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.thewizrd.extras.premium.ui.PremiumScreen
import com.thewizrd.simpleweather.fragments.SwipeDismissFragment
import kotlinx.coroutines.launch

class WearPremiumFragment : SwipeDismissFragment() {
    companion object {
        private const val TAG = "WearPremiumFragment"
    }

    private val premiumViewModel by viewModels<PremiumViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = super.onCreateView(inflater, container, savedInstanceState)!!

        if (root is ViewGroup) {
            root.addView(
                ComposeView(root.context).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setContent {
                        PremiumScreen()
                    }
                }
            )
        }

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            premiumViewModel.messages.collect {
                val msg = it.firstOrNull()

                if (msg != null) {
                    onMessageReceived(msg)
                }
            }
        }
    }

    private fun onMessageReceived(msg: Message) {
        when (msg) {
            is Message.Resource -> {
                showToast(msg.stringId, Toast.LENGTH_SHORT)
            }

            is Message.String -> {
                showToast(msg.message, Toast.LENGTH_SHORT)
            }
        }

        premiumViewModel.setMessageShown(msg)
    }
}