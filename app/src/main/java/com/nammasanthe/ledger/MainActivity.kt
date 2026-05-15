package com.nammasanthe.ledger

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Activity
import android.app.AlarmManager
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var prefs: SharedPreferences
    private lateinit var appRoot: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var tts: TextToSpeech

    private var language = "kn"
    private var activeOtp = ""
    private var activeSpeechTarget: EditText? = null
    private val money = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    private val orange = Color.rgb(255, 93, 0)
    private val orange2 = Color.rgb(255, 170, 0)
    private val deepOrange = Color.rgb(245, 50, 0)
    private val cream = Color.rgb(255, 248, 235)
    private val ink = Color.rgb(31, 41, 55)
    private val muted = Color.rgb(115, 125, 143)
    private val pink = Color.rgb(244, 0, 72)
    private val green = Color.rgb(0, 180, 96)
    private val purple = Color.rgb(147, 36, 255)
    private val blue = Color.rgb(45, 126, 255)

    private val dict = mapOf(
        "en" to mapOf(
            "app" to "Namma Santhe",
            "digital" to "Digital market",
            "hello" to "Welcome!",
            "login" to "Login",
            "vendorRole" to "Credit shopkeeper (Vendor)",
            "vendorSub" to "Give credit to your village customers",
            "customerRole" to "Credit taker (Customer)",
            "customerSub" to "Check what you owe to shops",
            "chooseLanguage" to "Choose language",
            "name" to "Name",
            "phone" to "Phone Number",
            "shop" to "Shop name",
            "sendOtp" to "Send OTP",
            "verify" to "Verify",
            "otp" to "OTP",
            "home" to "Home",
            "creditTab" to "Credit",
            "customers" to "Customers",
            "summary" to "Summary",
            "outstanding" to "Total Outstanding",
            "sales" to "Today's Sales",
            "received" to "Received",
            "quickActions" to "Quick Actions",
            "aiHelper" to "AI Helper",
            "aiSub" to "Smart ledger tips",
            "aiSummary" to "Smart Summary",
            "aiRisk" to "Collection Priority",
            "aiAction" to "Suggested Action",
            "aiSpeak" to "Speak AI Summary",
            "aiReminder" to "Send Smart Reminder",
            "voiceGuide" to "Voice Guide",
            "simpleMode" to "Simple Mode",
            "simpleOn" to "Simple Mode ON",
            "simpleOff" to "Simple Mode OFF",
            "dailyPlan" to "AI Daily Plan",
            "listenHelp" to "Listen help",
            "addCredit" to "Add Credit",
            "recordPayment" to "Record Payment",
            "dailySummary" to "Daily Summary",
            "pendingDues" to "Pending Dues",
            "viewAll" to "View All",
            "search" to "Search...",
            "selectCustomer" to "Select Customer",
            "searchName" to "Search name...",
            "addNewCustomer" to "Add New Customer",
            "existingCustomers" to "Existing Customers",
            "payment" to "Payment",
            "amount" to "Amount",
            "note" to "Note",
            "interestPercent" to "Interest %",
            "addInterest" to "Add Interest",
            "interestAdded" to "Interest added",
            "interestNote" to "Manual interest",
            "balance" to "Due",
            "clear" to "Clear",
            "delete" to "Delete",
            "history" to "History",
            "whatsapp" to "WhatsApp",
            "sms" to "SMS",
            "auto" to "Auto WhatsApp reminder",
            "oneDay" to "One day",
            "weekly" to "Weekly",
            "monthly" to "Monthly",
            "chooseReminder" to "Choose reminder schedule",
            "reminderSaved" to "WhatsApp reminder scheduled",
            "todayTotal" to "Today's Total Sales",
            "paymentsReceived" to "Payments Received",
            "creditGiven" to "Credit Given",
            "todayPending" to "Today's Pending",
            "totalTransactions" to "Total Transactions",
            "todayTransactions" to "Today's Transactions",
            "logout" to "Logout"
        ),
        "kn" to mapOf(
            "app" to "ನಮ್ಮ ಸಂತೆ",
            "digital" to "ಡಿಜಿಟಲ್ ಮಾರುಕಟ್ಟೆ",
            "hello" to "ಸ್ವಾಗತ!",
            "login" to "ಲಾಗಿನ್ ಆಗಿ",
            "vendorRole" to "ಸಾಲ ಕೊಡುವವರು (ವ್ಯಾಪಾರಿ)",
            "vendorSub" to "ನಿಮ್ಮ ಗ್ರಾಹಕರಿಗೆ ಉಧಾರಿ ನೀಡುತ್ತಿದ್ದೀರಿ",
            "customerRole" to "ಸಾಲ ತೆಗೆದುಕೊಳ್ಳುವವರು (ಗ್ರಾಹಕ)",
            "customerSub" to "ನಿಮ್ಮ ಅಂಗಡಿಯಿಂದ ಉಧಾರಿ ಪಡೆಯುತ್ತಿದ್ದೀರಿ",
            "chooseLanguage" to "ಭಾಷೆ ಆಯ್ಕೆಮಾಡಿ",
            "name" to "ಹೆಸರು",
            "phone" to "ಫೋನ್ ನಂಬರ್",
            "shop" to "ಅಂಗಡಿ ಹೆಸರು",
            "sendOtp" to "OTP ಕಳುಹಿಸಿ",
            "verify" to "ಪರಿಶೀಲಿಸಿ",
            "otp" to "OTP",
            "home" to "Home",
            "creditTab" to "Credit",
            "customers" to "ಗ್ರಾಹಕರು",
            "summary" to "Summary",
            "outstanding" to "Total Outstanding",
            "sales" to "Today's Sales",
            "received" to "Received",
            "quickActions" to "Quick Actions",
            "aiHelper" to "AI ಸಹಾಯಕ",
            "aiSub" to "ಸ್ಮಾರ್ಟ್ ಖಾತೆ ಸಲಹೆಗಳು",
            "aiSummary" to "ಸ್ಮಾರ್ಟ್ ಸಾರಾಂಶ",
            "aiRisk" to "ವಸೂಲಿ ಆದ್ಯತೆ",
            "aiAction" to "ಸೂಚಿಸಿದ ಕ್ರಮ",
            "aiSpeak" to "AI ಸಾರಾಂಶ ಓದಿ",
            "aiReminder" to "ಸ್ಮಾರ್ಟ್ ನೆನಪಿಸಿ",
            "voiceGuide" to "ಧ್ವನಿ ಸಹಾಯ",
            "simpleMode" to "ಸರಳ ಮೋಡ್",
            "simpleOn" to "ಸರಳ ಮೋಡ್ ON",
            "simpleOff" to "ಸರಳ ಮೋಡ್ OFF",
            "dailyPlan" to "AI ದಿನದ ಯೋಜನೆ",
            "listenHelp" to "ಸಹಾಯ ಕೇಳಿ",
            "addCredit" to "ಉಧಾರಿ ಸೇರಿಸಿ",
            "recordPayment" to "ಪಾವತಿ ದಾಖಲಿಸಿ",
            "dailySummary" to "ದೈನಿಕ ಸಾರಾಂಶ",
            "pendingDues" to "Pending Dues",
            "viewAll" to "View All",
            "search" to "ಹೆಸರು ಹುಡುಕಿ / Search...",
            "selectCustomer" to "ಗ್ರಾಹಕರನ್ನು ಆಯ್ಕೆ ಮಾಡಿ",
            "searchName" to "ಹೆಸರು ಹುಡುಕಿ / Search name...",
            "addNewCustomer" to "ಹೊಸ ಗ್ರಾಹಕ ಸೇರಿಸಿ",
            "existingCustomers" to "ಅಸ್ತಿತ್ವದಲ್ಲಿರುವ ಗ್ರಾಹಕರು",
            "payment" to "ಪಾವತಿ",
            "amount" to "ಮೊತ್ತ",
            "note" to "ಟಿಪ್ಪಣಿ",
            "interestPercent" to "ಬಡ್ಡಿ %",
            "addInterest" to "ಬಡ್ಡಿ ಸೇರಿಸಿ",
            "interestAdded" to "ಬಡ್ಡಿ ಸೇರಿಸಲಾಗಿದೆ",
            "interestNote" to "Manual interest",
            "balance" to "ಬಾಕಿ / Due",
            "clear" to "Clear",
            "delete" to "Delete",
            "history" to "History",
            "whatsapp" to "WhatsApp",
            "sms" to "SMS",
            "auto" to "Auto WhatsApp ನೆನಪಿಸಿ",
            "oneDay" to "ಒಂದು ದಿನ",
            "weekly" to "ವಾರಕ್ಕೊಮ್ಮೆ",
            "monthly" to "ತಿಂಗಳಿಗೆ ಒಮ್ಮೆ",
            "chooseReminder" to "ನೆನಪಿನ ಅವಧಿ ಆಯ್ಕೆಮಾಡಿ",
            "reminderSaved" to "WhatsApp ನೆನಪು ಸಿದ್ಧವಾಗಿದೆ",
            "todayTotal" to "ಇಂದಿನ ಒಟ್ಟು ಮಾರಾಟ / Today's Total Sales",
            "paymentsReceived" to "ಪಡೆದ ಹಣ",
            "creditGiven" to "ಉಧಾರಿ ಕೊಟ್ಟಿದ್ದು",
            "todayPending" to "ಇಂದಿನ ಬಾಕಿ / Today's Pending",
            "totalTransactions" to "ಒಟ್ಟು ವ್ಯವಹಾರಗಳು / Total Transactions",
            "todayTransactions" to "ಇಂದಿನ ವ್ಯವಹಾರಗಳು / Today's Transactions",
            "logout" to "Logout"
        ),
        "hi" to mapOf(
            "app" to "नम्मा संथे",
            "digital" to "डिजिटल बाजार",
            "hello" to "स्वागत!",
            "login" to "लॉगिन",
            "vendorRole" to "उधार देने वाले (दुकानदार)",
            "vendorSub" to "अपने ग्राहकों को उधार दीजिए",
            "customerRole" to "उधार लेने वाले (ग्राहक)",
            "customerSub" to "अपना दुकान उधार देखिए",
            "chooseLanguage" to "भाषा चुनें",
            "name" to "नाम",
            "phone" to "फोन नंबर",
            "shop" to "दुकान का नाम",
            "sendOtp" to "OTP भेजें",
            "verify" to "सत्यापित करें",
            "otp" to "OTP",
            "home" to "Home",
            "creditTab" to "Credit",
            "customers" to "ग्राहक",
            "summary" to "Summary",
            "outstanding" to "Total Outstanding",
            "sales" to "Today's Sales",
            "received" to "Received",
            "quickActions" to "Quick Actions",
            "aiHelper" to "AI सहायक",
            "aiSub" to "स्मार्ट खाता सुझाव",
            "aiSummary" to "Smart Summary",
            "aiRisk" to "Collection Priority",
            "aiAction" to "Suggested Action",
            "aiSpeak" to "AI Summary बोलें",
            "aiReminder" to "Smart Reminder भेजें",
            "voiceGuide" to "Voice Guide",
            "simpleMode" to "Simple Mode",
            "simpleOn" to "Simple Mode ON",
            "simpleOff" to "Simple Mode OFF",
            "dailyPlan" to "AI Daily Plan",
            "listenHelp" to "Help सुनें",
            "addCredit" to "उधार जोड़ें",
            "recordPayment" to "भुगतान दर्ज करें",
            "dailySummary" to "दैनिक सारांश",
            "pendingDues" to "Pending Dues",
            "viewAll" to "View All",
            "search" to "Search...",
            "selectCustomer" to "ग्राहक चुनें",
            "searchName" to "Search name...",
            "addNewCustomer" to "नया ग्राहक जोड़ें",
            "existingCustomers" to "Existing Customers",
            "payment" to "Payment",
            "amount" to "रकम",
            "note" to "नोट",
            "interestPercent" to "ब्याज %",
            "addInterest" to "ब्याज जोड़ें",
            "interestAdded" to "ब्याज जोड़ा गया",
            "interestNote" to "Manual interest",
            "balance" to "बकाया / Due",
            "clear" to "Clear",
            "delete" to "Delete",
            "history" to "History",
            "whatsapp" to "WhatsApp",
            "sms" to "SMS",
            "auto" to "Auto WhatsApp reminder",
            "oneDay" to "एक दिन",
            "weekly" to "साप्ताहिक",
            "monthly" to "मासिक",
            "chooseReminder" to "रिमाइंडर समय चुनें",
            "reminderSaved" to "WhatsApp reminder scheduled",
            "todayTotal" to "Today's Total Sales",
            "paymentsReceived" to "Payments Received",
            "creditGiven" to "Credit Given",
            "todayPending" to "Today's Pending",
            "totalTransactions" to "Total Transactions",
            "todayTransactions" to "Today's Transactions",
            "logout" to "Logout"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.requestFeature(Window.FEATURE_NO_TITLE)
        window.statusBarColor = Color.rgb(15, 23, 42)
        prefs = getSharedPreferences("namma_santhe", MODE_PRIVATE)
        language = prefs.getString("language", "kn") ?: "kn"
        tts = TextToSpeech(this, this)
        seedDemoData()
        rescheduleSavedWhatsAppReminders()
        requestRuntimePermissions()
        showStartOrHome()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) setTtsLanguage()
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }

    private fun requestRuntimePermissions() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        requestPermissions(permissions.toTypedArray(), 20)
    }

    private fun showStartOrHome() {
        if (currentUser() == null) showRoleChoice() else showHome()
    }

    private fun setShell(showBottomNav: Boolean, selected: String = "home") {
        appRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
        }
        content = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        appRoot.addView(content)
        if (showBottomNav) appRoot.addView(bottomNav(selected))
        setContentView(appRoot)
    }

    private fun scrollContent(background: Int = cream): LinearLayout {
        val scroll = ScrollView(this).apply {
            isFillViewport = false
            setBackgroundColor(background)
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(26), 0, dp(26), dp(24))
        }
        scroll.addView(body)
        content.removeAllViews()
        content.addView(scroll)
        return body
    }

    private fun showRoleChoice() {
        setShell(false)
        val body = scrollContent(Color.WHITE).apply {
            setPadding(0, 0, 0, dp(28))
        }
        body.addView(heroWelcome())
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(42), dp(28), dp(28))
            background = round(Color.WHITE, 34f, 34f, 0f, 0f)
        }
        body.addView(panel, LinearLayout.LayoutParams(-1, -2))
        panel.addView(centerText("${tr("hello")} 🙏", 24, true, ink))
        panel.addView(centerText(tr("login"), 16, false, muted))
        panel.addView(roleCard("🏪", tr("vendorRole"), tr("vendorSub"), orange, orange2) {
            prefs.edit().putString("pending_role", "creditor").apply()
            showLogin()
        })
        panel.addView(roleCard("🛒", tr("customerRole"), tr("customerSub"), blue, Color.rgb(99, 84, 255)) {
            prefs.edit().putString("pending_role", "debtor").apply()
            showLogin()
        })
        panel.addView(centerText(tr("chooseLanguage"), 14, false, Color.rgb(156, 163, 175)).apply {
            setPadding(0, dp(32), 0, dp(10))
        })
        panel.addView(languageChips())
    }

    private fun heroWelcome(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(48), dp(24), dp(48))
            background = gradient(orange, orange2, 0f)
            addView(TextView(this@MainActivity).apply {
                text = "🏪"
                textSize = 52f
                gravity = Gravity.CENTER
                background = round(Color.WHITE, 18f)
                setPadding(dp(18), dp(14), dp(18), dp(14))
            })
            addView(centerText(tr("app"), 34, true, Color.WHITE))
            addView(centerText(tr("digital"), 16, false, Color.WHITE))
        }
    }

    private fun showLogin() {
        setShell(false)
        val body = scrollContent()
        body.setPadding(dp(26), dp(30), dp(26), dp(30))
        body.addView(headerStrip("🏪", tr("app"), tr("login"), orange, orange2, false))
        val name = input(tr("name"), "👤")
        val phone = input(tr("phone"), "📞", InputType.TYPE_CLASS_PHONE)
        val shop = input(tr("shop"), "🏪")
        val otp = input(tr("otp"), "🔐", InputType.TYPE_CLASS_NUMBER)
        val vendorId = View.generateViewId()
        val customerId = View.generateViewId()
        val role = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
            addView(RadioButton(this@MainActivity).apply {
                text = tr("vendorRole")
                id = vendorId
                textSize = 13f
                setSingleLine(false)
                minHeight = dp(42)
                isChecked = prefs.getString("pending_role", "creditor") != "debtor"
            }, RadioGroup.LayoutParams(-1, dp(46)))
            addView(RadioButton(this@MainActivity).apply {
                text = tr("customerRole")
                id = customerId
                textSize = 13f
                setSingleLine(false)
                minHeight = dp(42)
                isChecked = prefs.getString("pending_role", "creditor") == "debtor"
            }, RadioGroup.LayoutParams(-1, dp(46)))
        }
        body.addView(card {
            addView(name)
            addView(phone)
            addView(shop)
            addView(role)
            addView(primaryButton(tr("sendOtp"), orange) {
                if (phone.text.toString().length != 10) {
                    toast("Enter a valid 10 digit phone")
                    return@primaryButton
                }
                activeOtp = (1000..9999).random().toString()
                speak("${tr("otp")} $activeOtp")
                toast("${tr("otp")}: $activeOtp")
            })
            addView(otp)
            addView(primaryButton(tr("verify"), pink) {
                if (name.text.isBlank() || activeOtp.isBlank() || otp.text.toString() != activeOtp) {
                    toast("Check name and OTP")
                    return@primaryButton
                }
                saveUser(
                    User(
                        UUID.randomUUID().toString(),
                        name.text.toString().trim(),
                        phone.text.toString().trim(),
                        if (role.checkedRadioButtonId == customerId) "debtor" else "creditor",
                        shop.text.toString().trim()
                    )
                )
                showHome()
            })
        })
        body.addView(secondaryButton("← ${tr("hello")}", orange) { showRoleChoice() })
    }

    private fun showHome() {
        setShell(true, "home")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        val user = currentUser() ?: return showRoleChoice()
        body.addView(homeHeader(user))

        val allTransactions = transactions()
        val today = dayKey(Date())
        val todayCredit = allTransactions.filter { it.type == "credit" && dayKey(Date(it.createdAt)) == today }.sumOf { it.amount }
        val todayPayment = allTransactions.filter { it.type == "payment" && dayKey(Date(it.createdAt)) == today }.sumOf { it.amount }

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
            setPadding(0, 0, 0, dp(14))
        }
        stats.addView(statCard("↗", tr("sales"), todayCredit, Color.rgb(0, 145, 80)), LinearLayout.LayoutParams(0, dp(152), 1f).apply { marginEnd = dp(8) })
        stats.addView(statCard("₹", tr("received"), todayPayment, Color.rgb(30, 75, 230)), LinearLayout.LayoutParams(0, dp(152), 1f).apply { marginStart = dp(8) })
        body.addView(stats)

        body.addView(sectionTitle("⚡", tr("quickActions"), null))
        val grid1 = actionRow(
            actionTile("+", tr("addCredit"), tr("creditTab"), pink) { showCredit("credit") },
            actionTile("₹", tr("recordPayment"), tr("payment"), green) { showCredit("payment") }
        )
        val grid2 = actionRow(
            actionTile("👥", tr("customers"), "", purple) { showCustomers() },
            actionTile("📅", tr("dailySummary"), "", orange) { showSummary() }
        )
        body.addView(grid1)
        body.addView(grid2)
        body.addView(aiBanner())
        body.addView(voiceGuideCard())

        body.addView(sectionTitle("🔴", tr("pendingDues"), tr("viewAll") + " →") { showCustomers() })
        body.addView(searchBox(tr("search"), null))
        customers().filter { balanceFor(it.id) > 0.0 }.take(4).forEach { body.addView(dueRow(it, orange, true)) }
        body.addView(secondaryButton(tr("logout"), orange) {
            prefs.edit().remove("user").apply()
            showRoleChoice()
        })
    }

    private fun homeHeader(user: User): LinearLayout {
        val outstanding = transactions().sumOf { if (it.type == "credit") it.amount else -it.amount }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(38), dp(20), dp(34))
            background = gradient(deepOrange, orange2, 0f, 0f, 28f, 28f)
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(this@MainActivity).apply {
                    text = "🏪\n${user.shopName.ifBlank { "Veg" }}"
                    textSize = 17f
                    setTextColor(Color.WHITE)
                    typeface = Typeface.DEFAULT_BOLD
                }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(circleButton("🌐") { cycleLanguage() })
                addView(circleButton("🔊") { speak("${tr("outstanding")} ${money.format(outstanding)}") })
                addView(circleButton("⇱") {
                    prefs.edit().remove("user").apply()
                    showRoleChoice()
                })
            })
            addView(text(tr("app"), 28, true, Color.WHITE).apply { setPadding(dp(48), 0, 0, 0) })
            addView(card(Color.TRANSPARENT, Color.argb(70, 255, 255, 255)) {
                addView(text(tr("outstanding").uppercase(Locale.US), 14, false, Color.WHITE))
                addView(text(money.format(outstanding), 42, true, Color.WHITE))
            }.apply { background = strokeRound(Color.argb(30, 255, 255, 255), Color.argb(95, 255, 255, 255), 20f) })
        }
    }

    private fun showCredit(type: String = "credit") {
        setShell(true, "credit")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        body.addView(headerStrip("📝", tr("addCredit"), "Add Credit (Udari)", pink, Color.rgb(237, 0, 85), true))
        body.addView(modeTabs(type))
        body.addView(stepTitle("1", tr("selectCustomer"), "Select Customer"))
        body.addView(searchBox(tr("searchName")) { })
        body.addView(addCustomerBanner())
        body.addView(text("${tr("existingCustomers").uppercase(Locale.US)} (${customers().size})", 14, true, muted).apply {
            setPadding(dp(4), dp(18), 0, dp(8))
        })
        customers().forEach { body.addView(creditCustomerRow(it, type)) }
    }

    private fun modeTabs(activeType: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = round(Color.argb(40, 255, 255, 255), 14f)
            setPadding(dp(4), dp(4), dp(4), dp(4))
            addView(tabButton("📝 ${tr("addCredit")} / Credit", activeType == "credit") { showCredit("credit") }, LinearLayout.LayoutParams(0, dp(58), 1f))
            addView(tabButton("💰 ${tr("payment")} / Payment", activeType == "payment") { showCredit("payment") }, LinearLayout.LayoutParams(0, dp(58), 1f))
        }
    }

    private fun showCustomers() {
        setShell(true, "customers")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        body.addView(headerStrip("👥", tr("customers"), "${tr("customers")} (${customers().size})", purple, Color.rgb(118, 24, 238), true))
        body.addView(searchBox(tr("search")) { })
        body.addView(card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(squareIcon("👥", purple))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(tr("addNewCustomer"), 20, true, ink))
                addView(text("Add New Customer", 16, false, muted))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(text("+", 30, false, Color.rgb(177, 91, 255)))
            setOnClickListener { showAddCustomerDialog() }
        })
        customers().forEach { body.addView(customerRow(it)) }
    }

    private fun showSummary() {
        setShell(true, "summary")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        body.addView(headerStrip("📊", tr("dailySummary"), tr("summary"), orange, deepOrange, true))
        body.addView(dateBar())
        val today = dayKey(Date())
        val todayItems = transactions().filter { dayKey(Date(it.createdAt)) == today }
        val credit = todayItems.filter { it.type == "credit" }.sumOf { it.amount }
        val payment = todayItems.filter { it.type == "payment" }.sumOf { it.amount }
        val pending = credit - payment
        body.addView(card {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(centerText(tr("todayTotal").uppercase(Locale.US), 14, false, muted))
            addView(centerText(money.format(credit), 44, true, ink))
            val row = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(summaryMini("↗", tr("paymentsReceived"), payment, Color.rgb(0, 150, 76)), LinearLayout.LayoutParams(0, dp(110), 1f).apply { marginEnd = dp(8) })
            row.addView(summaryMini("↘", tr("creditGiven"), credit, Color.rgb(225, 0, 25)), LinearLayout.LayoutParams(0, dp(110), 1f).apply { marginStart = dp(8) })
            addView(row)
        })
        body.addView(card(Color.rgb(255, 245, 245), Color.rgb(255, 205, 205)) {
            addView(text(tr("todayPending"), 15, false, muted))
            addView(text(money.format(pending), 34, true, Color.rgb(210, 0, 18)))
        })
        body.addView(card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(squareIcon("₹", Color.rgb(90, 130, 255)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(tr("totalTransactions"), 15, false, muted))
                addView(text(todayItems.size.toString(), 30, true, ink))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) })
        })
        body.addView(sectionTitle("📋", tr("todayTransactions").uppercase(Locale.US), null))
        todayItems.sortedByDescending { it.createdAt }.forEach { body.addView(transactionRow(it)) }
    }

    private fun showAiAssistant() {
        setShell(true, "home")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        body.addView(headerStrip("✨", tr("aiHelper"), tr("aiSub"), blue, purple, true))

        val insights = aiInsights()
        body.addView(card {
            addView(text("✨ ${tr("aiSummary")}", 22, true, ink))
            addView(text(insights.summary, 17, false, muted).apply { setPadding(0, dp(8), 0, 0) })
            addView(primaryButton(tr("aiSpeak"), blue) { speak(insights.spokenSummary) }.apply {
                layoutParams = LinearLayout.LayoutParams(-1, dp(58)).apply { setMargins(0, dp(16), 0, 0) }
            })
        })

        body.addView(card(Color.rgb(245, 243, 255), Color.rgb(221, 214, 254)) {
            addView(text("🧭 ${tr("dailyPlan")}", 22, true, purple))
            dailyPlanSteps(insights).forEachIndexed { index, step ->
                addView(text("${index + 1}. $step", 17, false, ink).apply { setPadding(0, dp(8), 0, 0) })
            }
        })

        body.addView(card(Color.rgb(255, 246, 246), Color.rgb(255, 205, 214)) {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(initialBubble("!", Color.rgb(255, 55, 85)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(tr("aiRisk"), 15, true, Color.rgb(210, 0, 30)))
                addView(text(insights.priority, 20, true, ink))
                addView(text(insights.priorityReason, 14, false, muted))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
        })

        body.addView(card(Color.rgb(241, 252, 246), Color.rgb(187, 247, 208)) {
            addView(text("⚡ ${tr("aiAction")}", 22, true, Color.rgb(0, 125, 69)))
            addView(text(insights.action, 17, false, ink).apply { setPadding(0, dp(8), 0, dp(8)) })
            if (insights.customer != null) {
                addView(primaryButton(tr("aiReminder"), green) { sendSmartReminder(insights.customer) }.apply {
                    layoutParams = LinearLayout.LayoutParams(-1, dp(58))
                })
            }
        })

        body.addView(sectionTitle("💡", "AI TIPS", null))
        insights.tips.forEachIndexed { index, tip ->
            body.addView(card {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(initialBubble((index + 1).toString(), if (index % 2 == 0) purple else orange))
                addView(text(tip, 16, false, ink), LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            })
        }

        body.addView(card {
            addView(text("🔊 ${tr("voiceGuide")}", 22, true, ink))
            addView(text("For rural users: tap this button anytime to hear what to do next.", 16, false, muted))
            addView(primaryButton(tr("listenHelp"), orange) { speak(screenGuideText()) })
            addView(secondaryButton(if (easyMode()) tr("simpleOn") else tr("simpleOff"), purple) {
                prefs.edit().putBoolean("easy_mode", !easyMode()).apply()
                showAiAssistant()
            })
        })
    }

    private fun showCustomerDetail(customerId: String) {
        val customer = customers().firstOrNull { it.id == customerId } ?: return showCustomers()
        setShell(true, "customers")
        val body = scrollContent()
        body.setPadding(dp(26), 0, dp(26), dp(26))
        body.addView(headerStrip(initial(customer.name), customer.name, "${tr("balance")}: ${money.format(balanceFor(customer.id))}", purple, blue, true))
        val amount = input(tr("amount"), "₹", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val note = input(tr("note"), "📝")
        val interestPercent = input(tr("interestPercent"), "%", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        body.addView(card {
            addView(amount)
            addView(note)
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(primaryButton(tr("addCredit"), pink) { saveEntry(customer.id, "credit", amount, note) }, LinearLayout.LayoutParams(0, dp(58), 1f).apply { marginEnd = dp(6) })
                addView(primaryButton(tr("recordPayment"), green) { saveEntry(customer.id, "payment", amount, note) }, LinearLayout.LayoutParams(0, dp(58), 1f).apply { marginStart = dp(6) })
            })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(secondaryButton(tr("whatsapp"), green) { sendWhatsApp(customer) }, LinearLayout.LayoutParams(0, dp(54), 1f).apply { marginEnd = dp(5) })
                addView(secondaryButton(tr("sms"), blue) { sendSms(customer) }, LinearLayout.LayoutParams(0, dp(54), 1f).apply { marginStart = dp(5) })
            })
            addView(secondaryButton("⏰ ${tr("auto")}", orange) { showReminderOptions(customer) })
        })
        body.addView(card(Color.rgb(255, 251, 235), Color.rgb(253, 230, 138)) {
            addView(text("₹ ${tr("addInterest")}", 22, true, Color.rgb(146, 64, 14)))
            addView(text("${tr("balance")}: ${money.format(balanceFor(customer.id))}", 16, false, muted))
            addView(interestPercent)
            addView(primaryButton(tr("addInterest"), orange) { addInterest(customer.id, interestPercent) })
        })
        body.addView(sectionTitle("📋", tr("history"), null))
        transactions().filter { it.customerId == customer.id }.sortedByDescending { it.createdAt }.forEach { body.addView(transactionRow(it)) }
    }

    private fun showAddCustomerDialog(afterSave: ((Customer) -> Unit)? = null) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(18), dp(24), dp(8))
        }
        val name = input(tr("name") + " *", "👤")
        val phone = input(tr("phone"), "📞", InputType.TYPE_CLASS_PHONE)
        val micName = secondaryButton("🎙 Tap mic to speak name", orange) { listenInto(name) }
        val micPhone = secondaryButton("🎙 Tap mic to speak phone", orange) { listenInto(phone) }
        box.addView(text("✨ ${tr("addNewCustomer")}", 24, true, ink))
        box.addView(name)
        box.addView(micName)
        box.addView(phone)
        box.addView(micPhone)
        val dialog = AlertDialog.Builder(this).setView(box).create()
        box.addView(primaryButton(tr("addNewCustomer"), purple) {
            if (name.text.isBlank()) return@primaryButton toast("Enter customer name")
            val customer = Customer(UUID.randomUUID().toString(), name.text.toString().trim(), phone.text.toString().trim(), System.currentTimeMillis())
            saveCustomers(customers() + customer)
            dialog.dismiss()
            if (afterSave != null) afterSave(customer) else showCustomers()
        })
        dialog.show()
        dialog.window?.setBackgroundDrawable(round(Color.WHITE, 26f))
    }

    private fun showEntryDialog(customer: Customer, type: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(18), dp(24), dp(8))
        }
        val amount = input(tr("amount"), "₹", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val note = input(tr("note"), "📝")
        box.addView(text(customer.name, 24, true, ink))
        box.addView(text(if (type == "credit") tr("addCredit") else tr("recordPayment"), 16, false, muted))
        box.addView(amount)
        box.addView(note)
        val dialog = AlertDialog.Builder(this).setView(box).create()
        box.addView(primaryButton(if (type == "credit") tr("addCredit") else tr("recordPayment"), if (type == "credit") pink else green) {
            saveEntry(customer.id, type, amount, note)
            dialog.dismiss()
        })
        dialog.show()
        dialog.window?.setBackgroundDrawable(round(Color.WHITE, 26f))
    }

    private fun saveEntry(customerId: String, type: String, amount: EditText, note: EditText) {
        val value = amount.text.toString().toDoubleOrNull()
        if (value == null || value <= 0.0) return toast("Enter valid amount")
        saveTransactions(
            transactions() + Transaction(
                UUID.randomUUID().toString(),
                customerId,
                value,
                type,
                note.text.toString().trim(),
                System.currentTimeMillis()
            )
        )
        speak("${tr("balance")} ${money.format(balanceFor(customerId))}")
        showCustomerDetail(customerId)
    }

    private fun addInterest(customerId: String, percentInput: EditText) {
        val percent = percentInput.text.toString().toDoubleOrNull()
        val balance = balanceFor(customerId)
        if (percent == null || percent <= 0.0) return toast("Enter valid interest percent")
        if (balance <= 0.0) return toast("No due amount for interest")
        val interestAmount = ((balance * percent) / 100.0)
        saveTransactions(
            transactions() + Transaction(
                UUID.randomUUID().toString(),
                customerId,
                interestAmount,
                "credit",
                "${tr("interestNote")} ${formatPercent(percent)}%",
                System.currentTimeMillis()
            )
        )
        toast("${tr("interestAdded")}: ${money.format(interestAmount)}")
        speak("${tr("interestAdded")} ${money.format(interestAmount)}. ${tr("balance")} ${money.format(balanceFor(customerId))}")
        showCustomerDetail(customerId)
    }

    private fun sendWhatsApp(customer: Customer) {
        val uri = Uri.parse("https://wa.me/91${customer.phone}?text=${Uri.encode(reminderMessage(customer))}")
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun sendSms(customer: Customer) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${customer.phone}"))
        intent.putExtra("sms_body", reminderMessage(customer))
        startActivity(intent)
    }

    private fun showReminderOptions(customer: Customer) {
        val labels = arrayOf(tr("oneDay"), tr("weekly"), tr("monthly"))
        AlertDialog.Builder(this)
            .setTitle(tr("chooseReminder"))
            .setItems(labels) { _, which ->
                when (which) {
                    0 -> scheduleWhatsAppReminder(customer, 24L * 60L * 60L * 1000L, 0L, labels[which])
                    1 -> scheduleWhatsAppReminder(customer, 7L * 24L * 60L * 60L * 1000L, 7L * 24L * 60L * 60L * 1000L, labels[which])
                    2 -> scheduleWhatsAppReminder(customer, 30L * 24L * 60L * 60L * 1000L, 30L * 24L * 60L * 60L * 1000L, labels[which])
                }
            }
            .show()
    }

    private fun scheduleWhatsAppReminder(customer: Customer, delayMs: Long, repeatMs: Long, label: String) {
        setWhatsAppAlarm(customer, delayMs, repeatMs, label)
        saveWhatsAppReminder(customer.id, label, System.currentTimeMillis() + delayMs, repeatMs)
        toast("${tr("reminderSaved")}: $label")
    }

    private fun setWhatsAppAlarm(customer: Customer, delayMs: Long, repeatMs: Long, label: String) {
        val message = reminderMessage(customer)
        val pending = PendingIntent.getBroadcast(
            this,
            (customer.id + label).hashCode(),
            Intent(this, ReminderReceiver::class.java).apply {
                putExtra("customer", customer.name)
                putExtra("amount", money.format(balanceFor(customer.id)))
                putExtra("phone", customer.phone)
                putExtra("message", message)
                putExtra("schedule", label)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = getSystemService(ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + delayMs
        if (repeatMs > 0L) {
            alarm.setRepeating(AlarmManager.RTC_WAKEUP, triggerAt, repeatMs, pending)
        } else {
            alarm.set(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun saveWhatsAppReminder(customerId: String, label: String, nextAt: Long, repeatMs: Long) {
        val all = JSONArray(prefs.getString("whatsapp_reminders", "[]") ?: "[]")
        val updated = JSONArray()
        for (i in 0 until all.length()) {
            val old = all.getJSONObject(i)
            if (!(old.optString("customerId") == customerId && old.optString("label") == label)) {
                updated.put(old)
            }
        }
        updated.put(
            JSONObject()
                .put("customerId", customerId)
                .put("label", label)
                .put("nextAt", nextAt)
                .put("repeatMs", repeatMs)
        )
        prefs.edit().putString("whatsapp_reminders", updated.toString()).apply()
    }

    private fun rescheduleSavedWhatsAppReminders() {
        val all = JSONArray(prefs.getString("whatsapp_reminders", "[]") ?: "[]")
        val now = System.currentTimeMillis()
        for (i in 0 until all.length()) {
            val item = all.getJSONObject(i)
            val customer = customers().firstOrNull { it.id == item.optString("customerId") } ?: continue
            if (balanceFor(customer.id) <= 0.0) continue
            val repeatMs = item.optLong("repeatMs")
            val nextAt = item.optLong("nextAt", now + 24L * 60L * 60L * 1000L)
            val futureAt = if (repeatMs > 0L && nextAt <= now) {
                now + repeatMs
            } else {
                nextAt
            }
            val delay = (futureAt - now).coerceAtLeast(60_000L)
            setWhatsAppAlarm(customer, delay, repeatMs, item.optString("label", tr("oneDay")))
        }
    }

    private fun reminderMessage(customer: Customer): String {
        return "Namaskara ${customer.name}, your Namma Santhe balance is ${money.format(balanceFor(customer.id))}. Please pay when possible."
    }

    private fun sendSmartReminder(customer: Customer) {
        val balance = money.format(balanceFor(customer.id))
        val message = when (language) {
            "kn" -> "ನಮಸ್ಕಾರ ${customer.name}, ನಿಮ್ಮ ಬಾಕಿ $balance ಇದೆ. ಸಾಧ್ಯವಾದಾಗ ದಯವಿಟ್ಟು ಪಾವತಿ ಮಾಡಿ. - Namma Santhe"
            "hi" -> "Namaste ${customer.name}, आपका बकाया $balance है. कृपया सुविधा अनुसार भुगतान करें. - Namma Santhe"
            else -> "Hello ${customer.name}, your balance is $balance. Please pay when possible. - Namma Santhe"
        }
        val uri = Uri.parse("https://wa.me/91${customer.phone}?text=${Uri.encode(message)}")
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun aiInsights(): AiInsights {
        val dueCustomers = customers()
            .map { it to balanceFor(it.id) }
            .filter { it.second > 0.0 }
            .sortedByDescending { it.second }
        val top = dueCustomers.firstOrNull()
        val totalDue = dueCustomers.sumOf { it.second }
        val today = dayKey(Date())
        val todayItems = transactions().filter { dayKey(Date(it.createdAt)) == today }
        val creditToday = todayItems.filter { it.type == "credit" }.sumOf { it.amount }
        val paymentToday = todayItems.filter { it.type == "payment" }.sumOf { it.amount }
        val collectionRate = if (creditToday <= 0.0) 100 else ((paymentToday / creditToday) * 100).toInt().coerceIn(0, 100)
        val topCustomer = top?.first
        val topAmount = top?.second ?: 0.0

        val summary = if (topCustomer == null) {
            "All customers are clear. Keep recording payments and credits daily."
        } else {
            "Total pending is ${money.format(totalDue)}. ${topCustomer.name} has the highest due at ${money.format(topAmount)}. Today's collection rate is $collectionRate%."
        }
        val priority = topCustomer?.let { "${it.name} • ${money.format(topAmount)}" } ?: "No risky dues"
        val reason = if (topAmount >= 300.0) "High amount due. Send a polite reminder today." else "Dues are small. Review again after today's market closes."
        val action = topCustomer?.let { "Send a WhatsApp reminder to ${it.name}, then record any partial payment immediately." }
            ?: "No reminder needed right now. Add new credit only after confirming the customer name."
        val tips = listOf(
            "Ask for partial payment first when the due is above ${money.format(300)}.",
            "Record payment as soon as cash is received to keep the daily summary correct.",
            "Use voice input for customer names when the market is busy.",
            "Check pending dues every evening and send reminders before closing."
        )
        return AiInsights(summary, summary, priority, reason, action, topCustomer, tips)
    }

    private fun listenInto(target: EditText) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 21)
            return
        }
        activeSpeechTarget = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, when (language) {
                "hi" -> "hi-IN"
                "en" -> "en-IN"
                else -> "kn-IN"
            })
        }
        startActivityForResult(intent, 88)
    }

    @Deprecated("Uses legacy Activity result API to avoid adding AndroidX dependencies.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 88 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!result.isNullOrBlank()) activeSpeechTarget?.setText(result)
        }
    }

    private fun roleCard(icon: String, title: String, sub: String, c1: Int, c2: Int, onClick: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(24), dp(18), dp(24))
            background = gradient(c1, c2, 18f)
            elevation = dp(7).toFloat()
            layoutParams = LinearLayout.LayoutParams(-1, dp(120)).apply { setMargins(0, dp(18), 0, 0) }
            addView(squareIcon(icon, Color.argb(58, 255, 255, 255)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(title, 22, true, Color.WHITE))
                addView(text(sub, 14, false, Color.WHITE))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(18) })
            addView(text("→", 28, false, Color.WHITE))
            setOnClickListener { onClick() }
        }
    }

    private fun headerStrip(icon: String, title: String, subtitle: String, c1: Int, c2: Int, back: Boolean): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
            background = gradient(c1, c2, 0f, 0f, 28f, 28f)
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (back) addView(circleButton("←") { showHome() })
                addView(text(icon, 28, false, Color.WHITE).apply { setPadding(if (back) dp(12) else 0, 0, dp(8), 0) })
                addView(LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(text(title, 28, true, Color.WHITE))
                    addView(text(subtitle, 15, false, Color.WHITE))
                }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(circleButton("🔊") { speak(title) })
            })
        }
    }

    private fun stepTitle(num: String, title: String, sub: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(20), 0, dp(8))
            addView(TextView(this@MainActivity).apply {
                text = num
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(orange)
                typeface = Typeface.DEFAULT_BOLD
                background = round(Color.rgb(255, 239, 214), 28f)
            }, LinearLayout.LayoutParams(dp(42), dp(42)))
            addView(text(title, 22, true, ink), LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(12) })
            addView(text(sub, 14, false, muted), LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(8) })
        }
    }

    private fun addCustomerBanner(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(18), dp(18))
            background = gradient(Color.rgb(177, 64, 255), Color.rgb(135, 30, 255), 16f)
            elevation = dp(7).toFloat()
            layoutParams = LinearLayout.LayoutParams(-1, dp(102)).apply { setMargins(0, dp(14), 0, dp(10)) }
            addView(squareIcon("👥+", Color.argb(65, 255, 255, 255)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text("+ ${tr("addNewCustomer")}", 23, true, Color.WHITE))
                addView(text("Add New Customer & Record Entry", 15, false, Color.WHITE))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(text("›", 34, false, Color.WHITE))
            setOnClickListener { showAddCustomerDialog { showEntryDialog(it, "credit") } }
        }
    }

    private fun aiBanner(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(18), dp(18))
            background = gradient(Color.rgb(40, 126, 255), Color.rgb(156, 39, 255), 18f)
            elevation = dp(7).toFloat()
            layoutParams = LinearLayout.LayoutParams(-1, dp(104)).apply { setMargins(0, dp(4), 0, dp(12)) }
            addView(squareIcon("✨", Color.argb(64, 255, 255, 255)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(tr("aiHelper"), 23, true, Color.WHITE))
                addView(text(tr("aiSub"), 15, false, Color.WHITE))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(text("›", 34, false, Color.WHITE))
            setOnClickListener { showAiAssistant() }
            pulseSoft(this)
        }
    }

    private fun voiceGuideCard(): View {
        return card(Color.rgb(255, 252, 235), Color.rgb(253, 230, 138)) {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(squareIcon("🔊", orange))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(tr("voiceGuide"), 20, true, ink))
                addView(text("Tap to hear simple steps in your language", 14, false, muted))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(secondaryButton(tr("listenHelp"), orange) { speak(screenGuideText()) }, LinearLayout.LayoutParams(dp(118), dp(if (easyMode()) 62 else 52)))
        }
    }

    private fun dailyPlanSteps(insights: AiInsights): List<String> {
        val dueCount = customers().count { balanceFor(it.id) > 0.0 }
        val topName = insights.customer?.name ?: "all customers"
        return listOf(
            "First call or remind $topName.",
            "Collect small partial payments from $dueCount pending customers.",
            "After receiving cash, tap Record Payment immediately.",
            "Before closing the shop, open Daily Summary and listen to the total."
        )
    }

    private fun screenGuideText(): String {
        val dueCustomers = customers().filter { balanceFor(it.id) > 0.0 }
        val totalDue = dueCustomers.sumOf { balanceFor(it.id) }
        val top = dueCustomers.maxByOrNull { balanceFor(it.id) }
        return when (language) {
            "kn" -> "ನಮ್ಮ ಸಂತೆ ಸಹಾಯ. ಬಾಕಿ ಮೊತ್ತ ${money.format(totalDue)}. ಮೊದಲು ${top?.name ?: "ಗ್ರಾಹಕ"} ಅವರಿಗೆ ನೆನಪಿಸಿ. ಹಣ ಬಂದರೆ Record Payment ಒತ್ತಿ."
            "hi" -> "Namma Santhe help. Total due is ${money.format(totalDue)}. First remind ${top?.name ?: "customer"}. When cash comes, tap Record Payment."
            else -> "Namma Santhe help. Total due is ${money.format(totalDue)}. First remind ${top?.name ?: "customer"}. When cash comes, tap Record Payment."
        }
    }

    private fun creditCustomerRow(customer: Customer, type: String): View {
        return card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(initialBubble(customer.name, orange))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(customer.name, 20, true, Color.rgb(15, 23, 42)))
                addView(text(customer.phone, 14, false, Color.rgb(148, 163, 184)))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(TextView(this@MainActivity).apply {
                text = money.format(balanceFor(customer.id))
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(244, 0, 40))
                gravity = Gravity.CENTER
                background = round(Color.rgb(255, 242, 244), 10f)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            })
            addView(text("›", 32, false, Color.rgb(203, 213, 225)).apply { setPadding(dp(14), 0, 0, 0) })
            setOnClickListener { showEntryDialog(customer, type) }
        }
    }

    private fun customerRow(customer: Customer): View {
        val balance = balanceFor(customer.id)
        return card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(initialBubble(customer.name, Color.rgb(174, 82, 255)))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(customer.name, 20, true, Color.rgb(15, 23, 42)))
                addView(text("♧ ${customer.phone}", 14, false, Color.rgb(148, 163, 184)))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.END
                addView(text(if (balance > 0) money.format(balance) else "✅ ${tr("clear")}", 20, true, if (balance > 0) Color.RED else Color.rgb(120, 140, 160)))
                addView(text(if (balance > 0) tr("balance") else "", 14, false, Color.RED))
            })
            addView(secondaryButton("🗑", Color.RED) {
                saveCustomers(customers().filterNot { it.id == customer.id })
                saveTransactions(transactions().filterNot { it.customerId == customer.id })
                showCustomers()
            }, LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginStart = dp(8) })
            setOnClickListener { showCustomerDetail(customer.id) }
        }
    }

    private fun dueRow(customer: Customer, orangeTone: Int, clickable: Boolean): View {
        return card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(initialBubble(customer.name, orangeTone))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(customer.name, 19, true, Color.rgb(15, 23, 42)))
                addView(text(customer.phone, 14, false, Color.rgb(148, 163, 184)))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.END
                addView(text(money.format(balanceFor(customer.id)), 21, true, Color.RED))
                addView(text("Due", 14, false, Color.RED))
            })
            if (clickable) setOnClickListener { showCustomerDetail(customer.id) }
        }
    }

    private fun transactionRow(item: Transaction): View {
        val customer = customers().firstOrNull { it.id == item.customerId }?.name ?: "Customer"
        val plus = item.type == "credit"
        return card {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(initialBubble(if (plus) "↑" else "₹", if (plus) Color.rgb(255, 75, 40) else green))
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(customer, 20, true, Color.rgb(15, 23, 42)))
                addView(text("${item.note.ifBlank { item.type }} • ${dateTime(item.createdAt)}", 14, false, muted))
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            addView(text((if (plus) "+" else "-") + money.format(item.amount), 20, true, if (plus) Color.RED else green))
        }
    }

    private fun statCard(icon: String, label: String, value: Double, color: Int): View {
        return card {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            addView(squareIcon(icon, Color.argb(45, Color.red(color), Color.green(color), Color.blue(color))).apply {
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            })
            addView(text(label, 13, false, muted).apply {
                setPadding(0, dp(8), 0, dp(2))
                setSingleLine(true)
            })
            addView(text(money.format(value), 25, true, color).apply {
                setSingleLine(true)
                includeFontPadding = false
            })
        }
    }

    private fun summaryMini(icon: String, label: String, value: Double, color: Int): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            background = strokeRound(Color.argb(20, Color.red(color), Color.green(color), Color.blue(color)), Color.argb(45, Color.red(color), Color.green(color), Color.blue(color)), 12f)
            addView(text("$icon $label", 14, true, color))
            addView(text(money.format(value), 24, true, color))
        }
    }

    private fun actionRow(left: View, right: View): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(left, LinearLayout.LayoutParams(0, dp(156), 1f).apply { marginEnd = dp(8); bottomMargin = dp(14) })
            addView(right, LinearLayout.LayoutParams(0, dp(156), 1f).apply { marginStart = dp(8); bottomMargin = dp(14) })
        }
    }

    private fun actionTile(icon: String, title: String, sub: String, color: Int, onClick: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(18), dp(18))
            background = gradient(color, darken(color), 16f)
            elevation = dp(6).toFloat()
            addView(squareIcon(icon, Color.argb(55, 255, 255, 255)).apply {
                layoutParams = LinearLayout.LayoutParams(dp(50), dp(50))
            })
            addView(text(title, 20, true, Color.WHITE).apply {
                setPadding(0, dp(14), 0, 0)
                setSingleLine(false)
                maxLines = 2
            })
            if (sub.isNotBlank()) addView(text(sub, 14, false, Color.WHITE))
            setOnClickListener { onClick() }
            animateIn(this)
        }
    }

    private fun dateBar(): View {
        return TextView(this).apply {
            text = "📅  ${SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())}                                      ▣"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(dp(18), dp(12), dp(18), dp(12))
            background = round(Color.argb(55, 255, 255, 255), 12f)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(-44), 0, dp(20)) }
        }
    }

    private fun sectionTitle(icon: String, label: String, trailing: String?, onTrail: (() -> Unit)? = null): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(10))
            addView(text(icon, 17, false, ink))
            addView(text(label.uppercase(Locale.US), 18, true, Color.rgb(91, 103, 125)), LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
            if (trailing != null) addView(text(trailing, 15, false, orange).apply { setOnClickListener { onTrail?.invoke() } })
        }
    }

    private fun searchBox(hint: String, mic: (() -> Unit)? = null): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val edit = input(hint, "⌕")
            addView(edit, LinearLayout.LayoutParams(0, dp(58), 1f))
            if (mic != null) {
                addView(circleButton("🎙") { listenInto(edit) }, LinearLayout.LayoutParams(dp(58), dp(58)).apply { marginStart = dp(10) })
            }
        }
    }

    private fun bottomNav(selected: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(6), dp(8), dp(6))
            setBackgroundColor(Color.WHITE)
            addView(navItem("🏠", tr("home"), selected == "home") { showHome() }, LinearLayout.LayoutParams(0, dp(72), 1f))
            addView(navItem("📝", tr("creditTab"), selected == "credit") { showCredit("credit") }, LinearLayout.LayoutParams(0, dp(72), 1f))
            addView(navItem("👥", tr("customers"), selected == "customers") { showCustomers() }, LinearLayout.LayoutParams(0, dp(72), 1f))
            addView(navItem("📊", tr("summary"), selected == "summary") { showSummary() }, LinearLayout.LayoutParams(0, dp(72), 1f))
        }
    }

    private fun navItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = if (selected) round(Color.rgb(255, 244, 232), 14f) else null
            addView(text(icon, 24, false, orange))
            addView(text(label, 12, selected, if (selected) deepOrange else Color.rgb(91, 103, 125)))
            setOnClickListener { onClick() }
        }
    }

    private fun languageChips(): View {
        return LinearLayout(this).apply {
            gravity = Gravity.CENTER
            listOf("kn" to "ಕನ್ನಡ", "hi" to "हिंदी", "en" to "English").forEach { (code, label) ->
                addView(TextView(this@MainActivity).apply {
                    text = label
                    textSize = 16f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(if (language == code) Color.WHITE else Color.rgb(75, 85, 99))
                    gravity = Gravity.CENTER
                    background = round(if (language == code) orange else Color.rgb(243, 244, 246), 12f)
                    setPadding(dp(18), dp(10), dp(18), dp(10))
                    setOnClickListener {
                        language = code
                        prefs.edit().putString("language", code).apply()
                        setTtsLanguage()
                        showRoleChoice()
                    }
                }, LinearLayout.LayoutParams(-2, -2).apply { setMargins(dp(5), 0, dp(5), 0) })
            }
        }
    }

    private fun tabButton(label: String, selected: Boolean, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (selected) Color.rgb(180, 0, 35) else Color.WHITE)
            background = if (selected) round(Color.WHITE, 10f) else round(Color.TRANSPARENT, 10f)
            setOnClickListener { onClick() }
        }
    }

    private fun primaryButton(label: String, color: Int, onClick: () -> Unit): Button {
        val height = if (easyMode()) dp(64) else dp(56)
        return Button(this).apply {
            text = label
            textSize = if (easyMode()) 19f else 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = round(color, 12f)
            minHeight = height
            layoutParams = LinearLayout.LayoutParams(-1, height).apply { setMargins(0, dp(8), 0, dp(8)) }
            setOnClickListener { onClick() }
        }
    }

    private fun secondaryButton(label: String, color: Int, onClick: () -> Unit): Button {
        val height = if (easyMode()) dp(58) else dp(50)
        return Button(this).apply {
            text = label
            textSize = if (easyMode()) 16f else 14f
            setTextColor(color)
            background = round(Color.argb(18, Color.red(color), Color.green(color), Color.blue(color)), 12f)
            minHeight = height
            layoutParams = LinearLayout.LayoutParams(-1, height).apply { setMargins(0, dp(6), 0, dp(6)) }
            setOnClickListener { onClick() }
        }
    }

    private fun input(hint: String, icon: String, inputTypeValue: Int = InputType.TYPE_CLASS_TEXT): EditText {
        val height = if (easyMode()) dp(66) else dp(58)
        return EditText(this).apply {
            setTextColor(ink)
            setHintTextColor(Color.rgb(148, 163, 184))
            this.hint = "$icon  $hint"
            inputType = inputTypeValue
            textSize = if (easyMode()) 18f else 16f
            isSingleLine = true
            background = strokeRound(Color.WHITE, Color.rgb(226, 232, 240), 12f)
            setPadding(dp(14), 0, dp(14), 0)
            minHeight = height
            layoutParams = LinearLayout.LayoutParams(-1, height).apply { setMargins(0, dp(8), 0, dp(8)) }
        }
    }

    private fun card(fill: Int = Color.WHITE, stroke: Int = Color.rgb(238, 232, 222), builder: LinearLayout.() -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = strokeRound(fill, stroke, 16f)
            elevation = dp(3).toFloat()
            setPadding(dp(20), dp(18), dp(20), dp(18))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(10), 0, dp(10)) }
            builder()
            animateIn(this)
        }
    }

    private fun squareIcon(icon: String, color: Int): TextView {
        return TextView(this).apply {
            text = icon
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = round(color, 12f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
        }
    }

    private fun initialBubble(name: String, color: Int): TextView {
        return TextView(this).apply {
            text = initial(name)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = round(color, 40f)
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
        }
    }

    private fun circleButton(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = round(Color.argb(42, 255, 255, 255), 28f)
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)).apply { marginStart = dp(8) }
        }
    }

    private fun text(value: String, sp: Int, bold: Boolean, color: Int): TextView {
        return TextView(this).apply {
            text = value
            textSize = (sp + if (easyMode() && sp in 13..24) 2 else 0).toFloat()
            setTextColor(color)
            includeFontPadding = true
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun centerText(value: String, sp: Int, bold: Boolean, color: Int): TextView {
        return text(value, sp, bold, color).apply { gravity = Gravity.CENTER }
    }

    private fun round(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius.toInt()).toFloat()
        }
    }

    private fun round(color: Int, topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadii = floatArrayOf(
                dp(topLeft.toInt()).toFloat(), dp(topLeft.toInt()).toFloat(),
                dp(topRight.toInt()).toFloat(), dp(topRight.toInt()).toFloat(),
                dp(bottomRight.toInt()).toFloat(), dp(bottomRight.toInt()).toFloat(),
                dp(bottomLeft.toInt()).toFloat(), dp(bottomLeft.toInt()).toFloat()
            )
        }
    }

    private fun strokeRound(fill: Int, stroke: Int, radius: Float): GradientDrawable {
        return round(fill, radius).apply { setStroke(dp(1), stroke) }
    }

    private fun gradient(c1: Int, c2: Int, radius: Float): GradientDrawable {
        return gradient(c1, c2, radius, radius, radius, radius)
    }

    private fun gradient(c1: Int, c2: Int, topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(c1, c2)).apply {
            cornerRadii = floatArrayOf(
                dp(topLeft.toInt()).toFloat(), dp(topLeft.toInt()).toFloat(),
                dp(topRight.toInt()).toFloat(), dp(topRight.toInt()).toFloat(),
                dp(bottomRight.toInt()).toFloat(), dp(bottomRight.toInt()).toFloat(),
                dp(bottomLeft.toInt()).toFloat(), dp(bottomLeft.toInt()).toFloat()
            )
        }
    }

    private fun animateIn(view: View) {
        view.alpha = 0f
        view.translationY = dp(14).toFloat()
        view.post {
            val fade = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f)
            val slide = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, dp(14).toFloat(), 0f)
            AnimatorSet().apply {
                playTogether(fade, slide)
                duration = 260
                interpolator = OvershootInterpolator(0.8f)
                start()
            }
        }
    }

    private fun pulseSoft(view: View) {
        view.postDelayed({
            val sx = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.025f, 1f)
            val sy = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.025f, 1f)
            AnimatorSet().apply {
                playTogether(sx, sy)
                duration = 1400
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
        }, 500)
    }

    private fun customers(): List<Customer> {
        val arr = JSONArray(prefs.getString("customers", "[]") ?: "[]")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Customer(o.getString("id"), o.getString("name"), o.optString("phone"), o.optLong("createdAt"))
        }
    }

    private fun saveCustomers(items: List<Customer>) {
        val arr = JSONArray()
        items.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("phone", it.phone).put("createdAt", it.createdAt)) }
        prefs.edit().putString("customers", arr.toString()).apply()
    }

    private fun transactions(): List<Transaction> {
        val arr = JSONArray(prefs.getString("transactions", "[]") ?: "[]")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Transaction(o.getString("id"), o.getString("customerId"), o.getDouble("amount"), o.getString("type"), o.optString("note"), o.optLong("createdAt"))
        }
    }

    private fun saveTransactions(items: List<Transaction>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("customerId", it.customerId)
                    .put("amount", it.amount)
                    .put("type", it.type)
                    .put("note", it.note)
                    .put("createdAt", it.createdAt)
            )
        }
        prefs.edit().putString("transactions", arr.toString()).apply()
    }

    private fun currentUser(): User? {
        val raw = prefs.getString("user", null) ?: return null
        val o = JSONObject(raw)
        return User(o.getString("id"), o.getString("name"), o.getString("phone"), o.getString("role"), o.optString("shopName"))
    }

    private fun saveUser(user: User) {
        prefs.edit().putString(
            "user",
            JSONObject()
                .put("id", user.id)
                .put("name", user.name)
                .put("phone", user.phone)
                .put("role", user.role)
                .put("shopName", user.shopName)
                .toString()
        ).apply()
    }

    private fun seedDemoData() {
        if (prefs.getBoolean("seeded", false)) return
        val people = listOf(
            Customer("c1", "ವೆಂಕಟೇಶ್ (Venkatesh)", "9876543214", System.currentTimeMillis()),
            Customer("c2", "ಲಕ್ಷ್ಮಿ (Lakshmi)", "9876543211", System.currentTimeMillis()),
            Customer("c3", "ರಾಮು (Ramu)", "9876543210", System.currentTimeMillis()),
            Customer("c4", "ಮಂಜು (Manju)", "9876543212", System.currentTimeMillis()),
            Customer("c5", "ಸರಸ್ವತಿ (Saraswati)", "9876543213", System.currentTimeMillis())
        )
        saveCustomers(people)
        saveTransactions(
            listOf(
                Transaction("t1", "c1", 350.0, "credit", "Vegetables", System.currentTimeMillis()),
                Transaction("t2", "c2", 300.0, "credit", "Groceries", System.currentTimeMillis()),
                Transaction("t3", "c3", 250.0, "credit", "Vegetables", System.currentTimeMillis()),
                Transaction("t4", "c4", 150.0, "credit", "Flowers", System.currentTimeMillis()),
                Transaction("t5", "c1", 1000.0, "payment", "Cash", System.currentTimeMillis())
            )
        )
        prefs.edit().putBoolean("seeded", true).apply()
    }

    private fun balanceFor(customerId: String): Double {
        return transactions().filter { it.customerId == customerId }.sumOf { if (it.type == "credit") it.amount else -it.amount }
    }

    private fun tr(key: String): String = dict[language]?.get(key) ?: dict["en"]?.get(key) ?: key

    private fun speak(value: String) {
        tts.speak(value, TextToSpeech.QUEUE_FLUSH, null, "namma-santhe-speech")
    }

    private fun setTtsLanguage() {
        tts.language = when (language) {
            "hi" -> Locale("hi", "IN")
            "en" -> Locale("en", "IN")
            else -> Locale("kn", "IN")
        }
    }

    private fun cycleLanguage() {
        language = when (language) {
            "kn" -> "hi"
            "hi" -> "en"
            else -> "kn"
        }
        prefs.edit().putString("language", language).apply()
        setTtsLanguage()
        showHome()
    }

    private fun initial(name: String): String = name.trim().firstOrNull()?.toString() ?: "?"

    private fun darken(color: Int): Int {
        return Color.rgb((Color.red(color) * 0.82).toInt(), (Color.green(color) * 0.82).toInt(), (Color.blue(color) * 0.82).toInt())
    }

    private fun dayKey(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    private fun dateTime(ms: Long): String = SimpleDateFormat("hh:mm a", Locale("en", "IN")).format(Date(ms))

    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()

    private fun easyMode(): Boolean = prefs.getBoolean("easy_mode", false)

    private fun formatPercent(value: Double): String {
        return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.2f", value)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("One activity navigation keeps hardware back predictable for this prototype.")
    override fun onBackPressed() {
        showHome()
    }
}

data class User(val id: String, val name: String, val phone: String, val role: String, val shopName: String)
data class Customer(val id: String, val name: String, val phone: String, val createdAt: Long)
data class Transaction(val id: String, val customerId: String, val amount: Double, val type: String, val note: String, val createdAt: Long)
data class AiInsights(
    val summary: String,
    val spokenSummary: String,
    val priority: String,
    val priorityReason: String,
    val action: String,
    val customer: Customer?,
    val tips: List<String>
)
