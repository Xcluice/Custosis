package com.xcluice.custosis

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.xcluice.custosis.data.CountdownConfig
import com.xcluice.custosis.data.CountdownFormatter
import com.xcluice.custosis.data.CustosisPrefs
import com.xcluice.custosis.data.NameConfig
import com.xcluice.custosis.service.CountdownTickerService
import com.xcluice.custosis.update.UpdateChecker
import com.xcluice.custosis.widget.CountdownWidgetProvider
import com.xcluice.custosis.widget.NameWidgetProvider
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var activeTab = "countdown"
    private lateinit var countdownCfg: CountdownConfig
    private lateinit var nameCfg: NameConfig

    private val previewHandler = Handler(Looper.getMainLooper())
    private val previewTicker = object : Runnable {
        override fun run() {
            renderCountdownPreview()
            previewHandler.postDelayed(this, 1000L)
        }
    }

    private lateinit var tabCountdown: TextView
    private lateinit var tabName: TextView
    private lateinit var previewCountdownWrapper: FrameLayout
    private lateinit var previewNameWrapper: FrameLayout
    private lateinit var panelCountdown: LinearLayout
    private lateinit var panelName: LinearLayout

    private lateinit var previewCountdownBg: ImageView
    private lateinit var pvHeadline: TextView
    private lateinit var pvDays: TextView
    private lateinit var pvSubtitle: TextView
    private lateinit var pvHours: TextView
    private lateinit var pvMinutes: TextView
    private lateinit var pvSeconds: TextView
    private lateinit var pvBoxSeconds: LinearLayout
    private lateinit var pvDateTag: TextView
    private lateinit var pvQuote: TextView

    private lateinit var previewNameBg: ImageView
    private lateinit var pvNameText: TextView
    private lateinit var pvNameSub: TextView

    private lateinit var etEventName: EditText
    private lateinit var etHeadline: EditText
    private lateinit var etQuote: EditText
    private lateinit var btnPickDate: TextView
    private lateinit var btnPickTime: TextView
    private lateinit var sbCdOpacity: SeekBar
    private lateinit var tvCdOpacityVal: TextView
    private lateinit var swLiveSeconds: SwitchCompat
    private lateinit var chipAccentChampagne: TextView
    private lateinit var chipAccentMono: TextView

    private lateinit var etCustomName: EditText
    private lateinit var etCustomSub: EditText
    private lateinit var chipFontSans: TextView
    private lateinit var chipFontSerif: TextView
    private lateinit var chipFontMono: TextView
    private lateinit var chipFontLight: TextView
    private lateinit var chipAlignLeft: TextView
    private lateinit var chipAlignCenter: TextView
    private lateinit var chipAlignRight: TextView
    private lateinit var sbNameSize: SeekBar
    private lateinit var tvNameSizeVal: TextView
    private lateinit var sbNameOpacity: SeekBar
    private lateinit var tvNameOpacityVal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        countdownCfg = CustosisPrefs.getCountdown(this)
        nameCfg = CustosisPrefs.getName(this)

        bindViews()
        populateInputs()
        setupListeners()

        findViewById<TextView>(R.id.tv_version_pill).text = "v${BuildConfig.VERSION_NAME}"

        val requestedTab = intent?.getStringExtra("open_tab")
        if (requestedTab == "name") {
            switchTab("name", animate = false)
        } else {
            switchTab("countdown", animate = false)
        }

        renderCountdownPreview()
        renderNamePreview()
        UpdateChecker.checkForUpdate(this)
    }

    override fun onResume() {
        super.onResume()
        previewHandler.removeCallbacks(previewTicker)
        previewHandler.post(previewTicker)
    }

    override fun onPause() {
        super.onPause()
        previewHandler.removeCallbacks(previewTicker)
    }

    private fun bindViews() {
        tabCountdown = findViewById(R.id.tab_countdown)
        tabName = findViewById(R.id.tab_name)
        previewCountdownWrapper = findViewById(R.id.preview_countdown_wrapper)
        previewNameWrapper = findViewById(R.id.preview_name_wrapper)
        panelCountdown = findViewById(R.id.panel_countdown)
        panelName = findViewById(R.id.panel_name)

        previewCountdownBg = findViewById(R.id.preview_countdown_bg)
        pvHeadline = findViewById(R.id.pv_headline)
        pvDays = findViewById(R.id.pv_days)
        pvSubtitle = findViewById(R.id.pv_subtitle)
        pvHours = findViewById(R.id.pv_hours)
        pvMinutes = findViewById(R.id.pv_minutes)
        pvSeconds = findViewById(R.id.pv_seconds)
        pvBoxSeconds = findViewById(R.id.pv_box_seconds)
        pvDateTag = findViewById(R.id.pv_date_tag)
        pvQuote = findViewById(R.id.pv_quote)

        previewNameBg = findViewById(R.id.preview_name_bg)
        pvNameText = findViewById(R.id.pv_name_text)
        pvNameSub = findViewById(R.id.pv_name_sub)

        etEventName = findViewById(R.id.et_event_name)
        etHeadline = findViewById(R.id.et_headline)
        etQuote = findViewById(R.id.et_quote)
        btnPickDate = findViewById(R.id.btn_pick_date)
        btnPickTime = findViewById(R.id.btn_pick_time)
        sbCdOpacity = findViewById(R.id.sb_cd_opacity)
        tvCdOpacityVal = findViewById(R.id.tv_cd_opacity_val)
        swLiveSeconds = findViewById(R.id.sw_live_seconds)
        chipAccentChampagne = findViewById(R.id.chip_accent_champagne)
        chipAccentMono = findViewById(R.id.chip_accent_mono)

        etCustomName = findViewById(R.id.et_custom_name)
        etCustomSub = findViewById(R.id.et_custom_sub)
        chipFontSans = findViewById(R.id.chip_font_sans)
        chipFontSerif = findViewById(R.id.chip_font_serif)
        chipFontMono = findViewById(R.id.chip_font_mono)
        chipFontLight = findViewById(R.id.chip_font_light)
        chipAlignLeft = findViewById(R.id.chip_align_left)
        chipAlignCenter = findViewById(R.id.chip_align_center)
        chipAlignRight = findViewById(R.id.chip_align_right)
        sbNameSize = findViewById(R.id.sb_name_size)
        tvNameSizeVal = findViewById(R.id.tv_name_size_val)
        sbNameOpacity = findViewById(R.id.sb_name_opacity)
        tvNameOpacityVal = findViewById(R.id.tv_name_opacity_val)
    }

    private fun populateInputs() {
        etEventName.setText(countdownCfg.eventName)
        etHeadline.setText(countdownCfg.headline)
        etQuote.setText(countdownCfg.quote)
        updateDateTimeButtons()
        sbCdOpacity.progress = countdownCfg.bgOpacity
        tvCdOpacityVal.text = "${countdownCfg.bgOpacity}%"
        swLiveSeconds.isChecked = countdownCfg.liveSeconds
        updateAccentChips()

        etCustomName.setText(nameCfg.name)
        etCustomSub.setText(nameCfg.subtitle)
        sbNameSize.progress = (nameCfg.fontSizeSp - 14).coerceIn(0, 30)
        tvNameSizeVal.text = "${nameCfg.fontSizeSp}sp"
        sbNameOpacity.progress = nameCfg.bgOpacity
        tvNameOpacityVal.text = "${nameCfg.bgOpacity}%"
        updateFontChips()
        updateAlignChips()
    }

    private fun setupListeners() {
        tabCountdown.setOnClickListener { switchTab("countdown", animate = true) }
        tabName.setOnClickListener { switchTab("name", animate = true) }

        findViewById<TextView>(R.id.btn_apply_now).setOnClickListener {
            saveAndBroadcast(showToast = true)
        }

        findViewById<TextView>(R.id.btn_add_to_home).setOnClickListener {
            saveAndBroadcast(showToast = false)
            requestPinActiveWidget()
        }

        etEventName.addSimpleWatcher {
            countdownCfg = countdownCfg.copy(eventName = it)
            saveAndBroadcast(false)
            renderCountdownPreview()
        }
        etHeadline.addSimpleWatcher {
            countdownCfg = countdownCfg.copy(headline = it)
            saveAndBroadcast(false)
            renderCountdownPreview()
        }
        etQuote.addSimpleWatcher {
            countdownCfg = countdownCfg.copy(quote = it)
            saveAndBroadcast(false)
            renderCountdownPreview()
        }

        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { timeInMillis = countdownCfg.targetMillis }
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    cal.set(Calendar.YEAR, year)
                    cal.set(Calendar.MONTH, month)
                    cal.set(Calendar.DAY_OF_MONTH, day)
                    countdownCfg = countdownCfg.copy(targetMillis = cal.timeInMillis)
                    updateDateTimeButtons()
                    saveAndBroadcast(false)
                    renderCountdownPreview()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnPickTime.setOnClickListener {
            val cal = Calendar.getInstance().apply { timeInMillis = countdownCfg.targetMillis }
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                    cal.set(Calendar.SECOND, 0)
                    countdownCfg = countdownCfg.copy(targetMillis = cal.timeInMillis)
                    updateDateTimeButtons()
                    saveAndBroadcast(false)
                    renderCountdownPreview()
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }

        sbCdOpacity.setOnSeekBarChangeListener(simpleSeekListener { p ->
            tvCdOpacityVal.text = "$p%"
            countdownCfg = countdownCfg.copy(bgOpacity = p)
            saveAndBroadcast(false)
            renderCountdownPreview()
        })

        swLiveSeconds.setOnCheckedChangeListener { _, isChecked ->
            countdownCfg = countdownCfg.copy(liveSeconds = isChecked)
            saveAndBroadcast(false)
            renderCountdownPreview()
        }

        chipAccentChampagne.setOnClickListener {
            countdownCfg = countdownCfg.copy(accentChampagne = true)
            updateAccentChips()
            saveAndBroadcast(false)
            renderCountdownPreview()
        }
        chipAccentMono.setOnClickListener {
            countdownCfg = countdownCfg.copy(accentChampagne = false)
            updateAccentChips()
            saveAndBroadcast(false)
            renderCountdownPreview()
        }

        etCustomName.addSimpleWatcher {
            nameCfg = nameCfg.copy(name = it)
            saveAndBroadcast(false)
            renderNamePreview()
        }
        etCustomSub.addSimpleWatcher {
            nameCfg = nameCfg.copy(subtitle = it)
            saveAndBroadcast(false)
            renderNamePreview()
        }

        val fontMap = listOf(
            chipFontSans to "sans",
            chipFontSerif to "serif",
            chipFontMono to "mono",
            chipFontLight to "light"
        )
        fontMap.forEach { (chip, key) ->
            chip.setOnClickListener {
                nameCfg = nameCfg.copy(fontStyle = key)
                updateFontChips()
                saveAndBroadcast(false)
                renderNamePreview()
            }
        }

        val alignMap = listOf(
            chipAlignLeft to "left",
            chipAlignCenter to "center",
            chipAlignRight to "right"
        )
        alignMap.forEach { (chip, key) ->
            chip.setOnClickListener {
                nameCfg = nameCfg.copy(alignment = key)
                updateAlignChips()
                saveAndBroadcast(false)
                renderNamePreview()
            }
        }

        sbNameSize.setOnSeekBarChangeListener(simpleSeekListener { p ->
            val sp = 14 + p
            tvNameSizeVal.text = "${sp}sp"
            nameCfg = nameCfg.copy(fontSizeSp = sp)
            saveAndBroadcast(false)
            renderNamePreview()
        })

        sbNameOpacity.setOnSeekBarChangeListener(simpleSeekListener { p ->
            tvNameOpacityVal.text = "$p%"
            nameCfg = nameCfg.copy(bgOpacity = p)
            saveAndBroadcast(false)
            renderNamePreview()
        })
    }

    private fun switchTab(tab: String, animate: Boolean) {
        activeTab = tab
        val isCd = tab == "countdown"

        tabCountdown.setBackgroundResource(if (isCd) R.drawable.bg_tab_selected else 0)
        tabCountdown.setTextColor(getColor(if (isCd) R.color.text_primary else R.color.text_secondary))
        tabName.setBackgroundResource(if (!isCd) R.drawable.bg_tab_selected else 0)
        tabName.setTextColor(getColor(if (!isCd) R.color.text_primary else R.color.text_secondary))

        val showPreview = if (isCd) previewCountdownWrapper else previewNameWrapper
        val hidePreview = if (isCd) previewNameWrapper else previewCountdownWrapper
        val showPanel = if (isCd) panelCountdown else panelName
        val hidePanel = if (isCd) panelName else panelCountdown

        hidePreview.visibility = View.GONE
        hidePanel.visibility = View.GONE
        showPreview.visibility = View.VISIBLE
        showPanel.visibility = View.VISIBLE

        if (animate) {
            showPreview.alpha = 0f
            showPreview.translationY = 12f
            showPreview.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220L)
                .setInterpolator(DecelerateInterpolator())
                .start()

            showPanel.alpha = 0f
            showPanel.translationY = 16f
            showPanel.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(240L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun renderCountdownPreview() {
        val parts = CountdownFormatter.compute(countdownCfg.targetMillis)
        previewCountdownBg.imageAlpha = ((countdownCfg.bgOpacity / 100f) * 255f).toInt()

        val accentColor = if (countdownCfg.accentChampagne) {
            Color.parseColor("#D4B483")
        } else {
            Color.parseColor("#E4E4E7")
        }
        pvHeadline.setTextColor(accentColor)

        if (countdownCfg.headline.isBlank()) {
            pvHeadline.visibility = View.GONE
        } else {
            pvHeadline.visibility = View.VISIBLE
            pvHeadline.text = countdownCfg.headline.trim()
        }

        if (parts.isReached) {
            pvDays.text = "0"
            pvSubtitle.text = if (countdownCfg.eventName.isNotBlank()) {
                "${countdownCfg.eventName.trim()} IS HERE"
            } else {
                "EVENT REACHED"
            }
        } else {
            pvDays.text = parts.days.toString()
            val label = countdownCfg.eventName.trim().ifEmpty { "EVENT" }
            pvSubtitle.text = "DAYS LEFT UNTIL $label"
        }

        pvHours.text = String.format("%02d", parts.hours)
        pvMinutes.text = String.format("%02d", parts.minutes)
        pvSeconds.text = String.format("%02d", parts.seconds)
        pvBoxSeconds.visibility = if (countdownCfg.liveSeconds) View.VISIBLE else View.GONE

        pvDateTag.text = if (countdownCfg.eventName.isNotBlank()) {
            "${parts.formattedDate} · ${countdownCfg.eventName.trim()}"
        } else {
            parts.formattedDate
        }

        if (countdownCfg.quote.isBlank()) {
            pvQuote.visibility = View.GONE
        } else {
            pvQuote.visibility = View.VISIBLE
            pvQuote.text = countdownCfg.quote.trim()
        }
    }

    private fun renderNamePreview() {
        previewNameBg.imageAlpha = ((nameCfg.bgOpacity / 100f) * 255f).toInt()
        pvNameText.text = nameCfg.name.ifBlank { "Custosis" }
        pvNameText.textSize = nameCfg.fontSizeSp.toFloat()

        pvNameText.typeface = when (nameCfg.fontStyle) {
            "serif" -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            "mono" -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            "light" -> Typeface.create("sans-serif-light", Typeface.NORMAL)
            else -> Typeface.create("sans-serif-medium", Typeface.BOLD)
        }

        val gravity = when (nameCfg.alignment) {
            "left" -> Gravity.START
            "right" -> Gravity.END
            else -> Gravity.CENTER_HORIZONTAL
        }
        pvNameText.gravity = gravity
        pvNameSub.gravity = gravity

        if (nameCfg.subtitle.isBlank()) {
            pvNameSub.visibility = View.GONE
        } else {
            pvNameSub.visibility = View.VISIBLE
            pvNameSub.text = nameCfg.subtitle.trim()
        }
    }

    private fun updateDateTimeButtons() {
        val d = Date(countdownCfg.targetMillis)
        btnPickDate.text = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(d)
        btnPickTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(d)
    }

    private fun updateAccentChips() {
        styleChip(chipAccentChampagne, countdownCfg.accentChampagne)
        styleChip(chipAccentMono, !countdownCfg.accentChampagne)
    }

    private fun updateFontChips() {
        styleChip(chipFontSans, nameCfg.fontStyle == "sans")
        styleChip(chipFontSerif, nameCfg.fontStyle == "serif")
        styleChip(chipFontMono, nameCfg.fontStyle == "mono")
        styleChip(chipFontLight, nameCfg.fontStyle == "light")
    }

    private fun updateAlignChips() {
        styleChip(chipAlignLeft, nameCfg.alignment == "left")
        styleChip(chipAlignCenter, nameCfg.alignment == "center")
        styleChip(chipAlignRight, nameCfg.alignment == "right")
    }

    private fun styleChip(chip: TextView, active: Boolean) {
        chip.setBackgroundResource(if (active) R.drawable.bg_chip_active else R.drawable.bg_chip_idle)
        chip.setTextColor(getColor(if (active) R.color.accent_champagne else R.color.text_secondary))
    }

    private fun saveAndBroadcast(showToast: Boolean) {
        CustosisPrefs.saveCountdown(this, countdownCfg)
        CustosisPrefs.saveName(this, nameCfg)
        CountdownWidgetProvider.updateAll(this)
        NameWidgetProvider.updateAll(this)
        CountdownTickerService.syncState(this)
        if (showToast) {
            Toast.makeText(this, "Widgets updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestPinActiveWidget() {
        val mgr = AppWidgetManager.getInstance(this)
        val provider = if (activeTab == "countdown") {
            ComponentName(this, CountdownWidgetProvider::class.java)
        } else {
            ComponentName(this, NameWidgetProvider::class.java)
        }
        if (mgr.isRequestPinAppWidgetSupported) {
            val ok = mgr.requestPinAppWidget(provider, null, null)
            if (!ok) {
                Toast.makeText(
                    this,
                    "Long-press your home screen → Widgets → Custosis",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                this,
                "Long-press your home screen → Widgets → Custosis",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun EditText.addSimpleWatcher(onChanged: (String) -> Unit) {
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                onChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun simpleSeekListener(onProgress: (Int) -> Unit) =
        object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) onProgress(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
}
