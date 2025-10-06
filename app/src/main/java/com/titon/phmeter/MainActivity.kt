package com.titon.phmeter

import android.Manifest
import android.animation.Animator
import android.animation.ValueAnimator
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import com.codedillo.tinydb.TinyDB
import com.titon.phmeter.adapter.MainPagerAdapter
import com.titon.phmeter.database.MainViewModel
import com.titon.phmeter.databinding.ActivityMainBinding
import com.titon.phmeter.dialog.NoLocationDialog
import com.titon.phmeter.dialog.PermissionDialog
import com.titon.phmeter.model.Notification
import com.titon.phmeter.utility.Config
import com.titon.phmeter.utility.Log
import com.titon.phmeter.utility.SingleToast
import com.titon.phmeter.utility.UDP
import com.titon.phmeter.utility.WiFi
import com.titon.phmeter.utility.dip
import com.titon.phmeter.utility.makeTimer
import com.titon.phmeter.utility.scaleOnClick
import kotlin.getValue

class MainActivity : AppCompatActivity() {
    private lateinit var mBinding: ActivityMainBinding
    private lateinit var mLocationPermissionLauncher: ActivityResultLauncher<String>

    private val mMainViewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        WiFi.initialize(applicationContext)
        UDP.initialize(applicationContext)
        TinyDB.initialize(applicationContext)
        SingleToast.initialize(applicationContext)

        WiFi.enableLog()
        Log.enable(Log.Priority.ASSERT)

        mMainViewModel.attachToLifecycle(lifecycle)

        Config.loadApp(applicationContext) {
            mMainViewModel.setClientID(it.name, it.id)
        }

        Config.loadDevice {
            mMainViewModel.join(it.key)
        }

        Config.loadPhSensor()

        ViewCompat.setOnApplyWindowInsetsListener(mBinding.root) { _, insets ->
            val bottomBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            mBinding.ivNavigationPlaceHolder.apply {
                if (layoutParams.height == bottomBar.bottom) {
                    return@apply
                }

                val params = layoutParams.apply {
                    height = bottomBar.bottom
                }
                layoutParams = params
            }
            return@setOnApplyWindowInsetsListener insets
        }

        val pagerAdapter = MainPagerAdapter(this@MainActivity)

        mBinding.viewPager.apply {
            adapter = pagerAdapter
            isUserInputEnabled = false
            offscreenPageLimit = 2
        }

        mBinding.bottomNavigation.setOnItemSelectedListener {
            mBinding.viewPager.setCurrentItem(it, false)
            mBackPressedCallback.isEnabled = it != 0
        }

        mMainViewModel.notification.observe(this) { notification ->
            if (notification == null) {
                hideNotification()
            } else {
                showNotification(notification)
            }
        }

        mMainViewModel.phSensor.observe(this) {
            Config.updatePhSensor(it)
        }

        fun openNoLocationDialog() {
            NoLocationDialog(
                onPermit = {
                    mLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                },
                onExit = {
                    finish()
                }
            ).show(supportFragmentManager, "dialog_no_permission")
        }

        mLocationPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                if (!isGranted) {
                    openNoLocationDialog()
                }
            }

        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Do Nothing
            }

            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                PermissionDialog(
                    onContinue = {
                        mLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onReject = {
                        openNoLocationDialog()
                    }
                ).show(supportFragmentManager, "dialog_permission")
            }

            else -> {
                PermissionDialog(
                    onContinue = {
                        mLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onReject = {
                        openNoLocationDialog()
                    }
                ).show(supportFragmentManager, "dialog_permission")
            }
        }

        mBinding.root.doOnLayout {
            mBinding.cvNotificationContainer.translationX = -mBinding.root.measuredWidth.toFloat()
        }

        mBinding.cvCloseNotification.scaleOnClick {
            hideNotification()
        }

        onBackPressedDispatcher.addCallback(mBackPressedCallback)
    }

    private val notificationTimer = makeTimer(5000) {
        mMainViewModel.setNotification(null)
    }

    private fun showNotification(notification: Notification) {
        notificationTimer.cancel()
        mBinding.tvNotification.text = notification.message
        mBinding.ivNotification.setImageResource(
            if (notification.isError) R.drawable.round_nearby_error
            else R.drawable.round_check
        )
        mBinding.cvNotification.setCardBackgroundColor(
            getColor(
                if (notification.isError) R.color.red
                else R.color.green
            )
        )

        fun show() {
            mBinding.cvNotificationContainer.apply {
                visibility = View.VISIBLE
                post {
                    animate()
                        .setDuration(300)
                        .translationX(0f)
                        .withEndAction {
                            notificationTimer.start()
                        }
                }
            }
        }

        if (mBinding.cvNotificationContainer.translationX == 0f) {
            hideNotification(::show)
        } else {
            show()
        }
    }

    private fun hideNotification(onFinish: (() -> Unit)? = null) {
        notificationTimer.cancel()
        mBinding.root.doOnLayout {
            mBinding.cvNotificationContainer
                .animate()
                .setDuration(300)
                .translationX(-mBinding.root.measuredWidth.toFloat())
                .withEndAction {
                    if (onFinish != null) {
                        onFinish()
                    } else {
                        mBinding.cvNotificationContainer.visibility = View.GONE
                    }
                }
        }
    }

    private var updateAnimator = ValueAnimator()

    private fun showSensorUpdate() {
        updateAnimator.cancel()
        mBinding.clSensorUpdate.apply {
            visibility = View.VISIBLE
            post {
                val params = (layoutParams as ViewGroup.MarginLayoutParams)
                updateAnimator = ValueAnimator.ofInt(params.bottomMargin, 0).apply {
                    addUpdateListener {
                        params.bottomMargin = it.animatedValue as Int
                        layoutParams = params
                    }
                    duration = 200
                    start()
                }
            }
        }
    }

    private fun hideSensorUpdate() {
        updateAnimator.cancel()
        mBinding.clSensorUpdate.apply {
            visibility = View.VISIBLE
            post {
                val params = (layoutParams as ViewGroup.MarginLayoutParams)
                updateAnimator = ValueAnimator.ofInt(params.bottomMargin, (-48).dip).apply {
                    addUpdateListener {
                        params.bottomMargin = it.animatedValue as Int
                        layoutParams = params
                    }

                    addListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator) {}
                        override fun onAnimationCancel(animation: Animator) {}
                        override fun onAnimationRepeat(animation: Animator) {}

                        override fun onAnimationEnd(animation: Animator) {
                            visibility = View.GONE
                        }
                    })

                    duration = 200
                    start()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        UDP.release()
    }

    private val mBackPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            mBinding.bottomNavigation.currentItem = 0
        }
    }
}