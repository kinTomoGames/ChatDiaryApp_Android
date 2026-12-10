package com.kintomo.livedialyapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.applandeo.materialcalendarview.EventDay
import com.applandeo.materialcalendarview.listeners.OnDayClickListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.kintomo.livedialyapp.db.AppDatabase
import com.kintomo.livedialyapp.db.DiaryDao
import com.kintomo.livedialyapp.db.DiaryListEntity
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList
import kotlin.concurrent.thread


class MainActivity : AppCompatActivity(), DiaryViewHolder.ItemClickListener, View.OnClickListener,
    Animation.AnimationListener, OnDayClickListener {

    companion object {
        lateinit var database: AppDatabase
    }

    private lateinit var inputFieldBackground: View
    private lateinit var simpleCalendarView: View
    private lateinit var editingDayShowingTextView: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var materialCalendarView: com.applandeo.materialcalendarview.CalendarView
    private lateinit var taihenImage: ImageView
    private lateinit var recyclerAdapter: RecyclerAdapter
    private lateinit var messageListAdapter: ArrayList<String>
    private lateinit var messageTimeListAdapter: ArrayList<String>
    private lateinit var dayListAdapter: ArrayList<String>
    private lateinit var editText: EditText
    private lateinit var dao: DiaryDao

    private var lastDay: String = ""

    private val layoutManager =
        LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

    private lateinit var inputManager: InputMethodManager

    private var isEditing: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 広告初期設定
        initAds()

        // AppDatabaseをビルドする
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "diary_database"
        ).build()

        recyclerView = findViewById(R.id.diary_show_list)
        editText = findViewById(R.id.diary_input)
        taihenImage = findViewById(R.id.taihen_image)
        val sendButton: Button = findViewById(R.id.send_button)
        sendButton.setOnClickListener(this)
        val calendarBackButton: ImageButton = findViewById(R.id.calendar_back_button)
        simpleCalendarView = findViewById(R.id.simple_calendar)

        materialCalendarView = findViewById(R.id.material_calendar_view)
        materialCalendarView.setOnDayClickListener(this)

        editingDayShowingTextView = findViewById(R.id.editing_day_showing)

        inputFieldBackground = findViewById(R.id.input_field_background)

        inputManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager

        // カレンダーから現在の日付をセットする
        setCalendarLastDay()

        messageListAdapter = ArrayList()
        messageTimeListAdapter = ArrayList()
        dayListAdapter = ArrayList()
        dao = database.diaryDao()
        thread {
            val messageList = getMessageListOfDay(dao, lastDay)
            messageListAdapter.addAll(messageList)

            val messageTimeList = getMessageTimeListOfDay(dao, lastDay)
            messageTimeListAdapter.addAll(messageTimeList)

            setRecyclerView()

            updateCalendarEvents(true, lastDay)
        }

        editText.setOnFocusChangeListener { v, b ->
            if (!b) return@setOnFocusChangeListener

            // 入力中になるため、シンプル画面にする
            if (isEditing) {
                // 既に入力中の場合、何もしない
                return@setOnFocusChangeListener
            }
            isEditing = true
            editingDayShowingTextView.text = getLastDayReplace(lastDay)
            materialCalendarView.visibility = View.GONE
            simpleCalendarView.visibility = View.VISIBLE

            // RecyclerViewの描画がおかしくなるので再描画する
            setRecyclerView()
        }

        calendarBackButton.setOnClickListener {
            // カレンダー画面に戻る
            if (!isEditing) {
                // 既にカレンダー画面の場合、何もしない
                return@setOnClickListener
            }
            isEditing = false
            // キーボードを閉じる
            clearKeyboard(it)
            simpleCalendarView.visibility = View.GONE
            materialCalendarView.visibility = View.VISIBLE

            // RecyclerViewの描画がおかしくなるので再描画する
            setRecyclerView()
        }

        materialCalendarView.setOnForwardPageChangeListener {
            // 次の月選択時
            setOnForwardOrPreviousPage()
        }
        materialCalendarView.setOnPreviousPageChangeListener {
            // 前の月選択時
            setOnForwardOrPreviousPage()
        }
    }

    private fun initAds() {
        if (BuildConfig.DEBUG) {
            return
        }
        MobileAds.initialize(this)

        val adView = findViewById<AdView>(R.id.adView)

        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
    }

    private fun setRecyclerView() {
        recyclerAdapter = RecyclerAdapter(this, this, messageListAdapter, messageTimeListAdapter)
        // リストを表示する
        recyclerView.post {
            recyclerView.setHasFixedSize(true)
            recyclerView.layoutManager = layoutManager
            recyclerView.adapter = recyclerAdapter
        }
    }

    private fun setCalendarLastDay() {
        val calendarDate = Calendar.getInstance()
        val date: Date = calendarDate.time

        val calendarDayFormat = SimpleDateFormat("yyyyMMdd", Locale.JAPAN)
        lastDay = calendarDayFormat.format(date)
    }

    @SuppressLint("SimpleDateFormat")
    private fun changeCalendarListFromDays(days: List<String>): MutableList<Calendar> {
        val calendarList: MutableList<Calendar> = mutableListOf()
        val dayFormat = SimpleDateFormat("yyyyMMdd")
        for (day in days) {
            val date: Date? = dayFormat.parse(day)
            val calendar: Calendar = Calendar.getInstance()
            calendar.time = date
            calendarList.add(calendar)
        }
        return calendarList
    }

    @SuppressLint("SimpleDateFormat")
    private fun getLastDayCalendarEventDay(day: String): Calendar {
        val dayFormat = SimpleDateFormat("yyyyMMdd")
        val date: Date? = dayFormat.parse(day)
        val calendar: Calendar = Calendar.getInstance()

        calendar.time = date

        return calendar
    }

    override fun onItemClick(view: View, position: Int) {

    }

    override fun onClick(view: View?) {
        if (view == null) {
            return
        }
        if (view.id == R.id.send_button) {
            // 送信ボタンを押下した時の処理
            // ボタンクリックのタイミングでキーボードを閉じる
            clearKeyboard(view)
            val message = editText.text
            val messageString = message.toString()
            val messageTimeString = getNowDateString(lastDay)
            message.clear()
            if (messageString.isEmpty()) {
                return
            }

            messageListAdapter.add(messageString)
            messageTimeListAdapter.add(messageTimeString)

            if (messageString.contains("楽しかった")) {
                startTaihenAnimation()
            }

            thread {
                val messageCount = dao.loadAllDiary().size + 1
                dao.saveDiary(
                    DiaryListEntity(
                        messageCount,
                        lastDay,
                        messageString,
                        getNowDateString(lastDay)
                    )
                )
                if (dayListAdapter.indexOf(lastDay) < 0) {
                    // まだ、DBにデータが入っていない場合、データを取得する
                    val dayList =
                        getDayListOfMonth(dao, getYearMonthStringFromSelectDay(lastDay))
                    dayListAdapter.addAll(dayList)
                }
                // RecyclerViewの描画がおかしくなるので再描画する
                setRecyclerView()
            }
        }
    }

    private fun getNowDateString(selectedDay: String): String {
        val nowDate: LocalDateTime = LocalDateTime.now()
        val nowDayFormat = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.JAPAN)

        val nowDayInt = nowDayFormat.format(nowDate).toIntOrNull()
        val selectedDayInt = selectedDay.toIntOrNull()
        if (nowDayInt == null || selectedDayInt == null) {
            return "未読"
        }

        return when {
            nowDayInt == selectedDayInt -> {
                val nowDateFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.JAPAN)
                nowDateFormat.format(nowDate)
            }
            nowDayInt > selectedDayInt -> {
                // 選択している日付が現在の日付より後の場合、既読
                "既読"
            }
            else -> {
                // 選択している日付が現在の日付より前の場合、未読
                "未読"
            }
        }
    }

    private fun getYearMonthStringFromSelectDay(selectedDay: String): String {
        return selectedDay.substring(0, 5)
    }

    private fun getLastDayReplace(lastDay: String): String {
        val year: String = lastDay.substring(0, 4)
        val month: String = lastDay.substring(4, 6)
        val day: String = lastDay.substring(6, 8)

        val localDateFormat = "$year-$month-$day"
        val date = LocalDate.parse(localDateFormat, DateTimeFormatter.ISO_DATE)

        return year + "年" + month + "月" + day + "日 " + getLastDayOfWeek(date.dayOfWeek)
    }

    private fun getLastDayOfWeek(dayOfWeek: DayOfWeek): String {
        when (dayOfWeek) {
            DayOfWeek.MONDAY -> {
                return "(月)"
            }
            DayOfWeek.TUESDAY -> {
                return "(火)"
            }
            DayOfWeek.WEDNESDAY -> {
                return "(水)"
            }
            DayOfWeek.THURSDAY -> {
                return "(木)"
            }
            DayOfWeek.FRIDAY -> {
                return "(金)"
            }
            DayOfWeek.SATURDAY -> {
                return "(土)"
            }
            DayOfWeek.SUNDAY -> {
                return "(日)"
            }
            else -> {
                return ""
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
//            R.id.menu_setting -> {
//                // 設定ボタン押下時
//                true
//            }
            R.id.menu_privacy_policy -> {
                // プライバシーポリシーボタン押下時、プライバシー画面に遷移する
                startActivity(Intent(this, WebViewActivity::class.java))
                true
            }
            else -> {
                // それ以外、基本はいらない
                super.onOptionsItemSelected(item)
            }
        }
    }

    /**
     * メインスレッドでは呼び出さないでね！
     */
    private fun getMessageListOfDay(dao: DiaryDao, selectedDay: String): List<String> {
        val messageListOfSelectedDay = dao.loadMessageOfDay(selectedDay)
        val messageList: MutableList<String> = mutableListOf()
        for (message in messageListOfSelectedDay) {
            messageList.add(message.message)
        }
        return messageList.toList()
    }

    /**
     * メインスレッドでは呼び出さないでね！
     * @param selectedDay yyyyMM形式の日付
     */
    private fun getDayListOfMonth(dao: DiaryDao, selectedDay: String): List<String> {
        val dayListOfSelectedDay = dao.loadYearMonthOfDay(selectedDay)
        val dayList: MutableList<String> = mutableListOf()
        for (message in dayListOfSelectedDay) {
            dayList.add(message.day)
        }
        return dayList.toList()
    }

    /**
     * メインスレッドでは呼び出さないでね！
     */
    private fun getMessageTimeListOfDay(dao: DiaryDao, selectedDay: String): List<String> {
        val messageListOfSelectedDay = dao.loadMessageOfDay(selectedDay)
        val messageTimeList: MutableList<String> = mutableListOf()
        for (message in messageListOfSelectedDay) {
            messageTimeList.add(message.messageTime)
        }
        return messageTimeList.toList()
    }

    /**
     * メインスレッドでは呼び出さないでね！
     */
    private fun updateCalendarEvents(isGetDayList: Boolean, updateDay: String) {
        if (isGetDayList) {
            val dayList =
                getDayListOfMonth(dao, getYearMonthStringFromSelectDay(updateDay))
            dayListAdapter.addAll(dayList)
        }

        val calendarEventDays = changeCalendarListFromDays(dayListAdapter)
        val lastDayCalendarEventDay = getLastDayCalendarEventDay(lastDay)
        runOnUiThread {
            setCalendarEvents(calendarEventDays, lastDayCalendarEventDay)
        }
    }

    private fun clearKeyboard(view: View) {
        inputManager.hideSoftInputFromWindow(
            view.windowToken,
            InputMethodManager.HIDE_NOT_ALWAYS
        )
        editText.clearFocus()
    }

    private fun startTaihenAnimation() {
        taihenImage.visibility = View.VISIBLE
        val alpha = AlphaAnimation(0f, 1f) // 透明度を1から0.1に変化させる
        alpha.duration = 3000 // 3000msかけてアニメーションする
        alpha.setAnimationListener(this)
        taihenImage.startAnimation(alpha) // アニメーション適用
    }

    override fun onAnimationStart(p0: Animation?) {
    }

    override fun onAnimationEnd(p0: Animation?) {
        taihenImage.visibility = View.GONE
    }

    override fun onAnimationRepeat(p0: Animation?) {
    }

    /**
     * マテリアルカレンダーViewの実装
     */
    override fun onDayClick(eventDay: EventDay?) {
        val calendar: Calendar = eventDay?.calendar ?: Calendar.getInstance()

        val date: Date = calendar.time ?: Date()

        var calendarDayFormat = SimpleDateFormat("yyyy", Locale.JAPAN)
        val year: Int = calendarDayFormat.format(date).toInt()
        calendarDayFormat = SimpleDateFormat("MM", Locale.JAPAN)
        val month: Int = calendarDayFormat.format(date).toInt()
        calendarDayFormat = SimpleDateFormat("dd", Locale.JAPAN)
        val dayOfMonth: Int = calendarDayFormat.format(date).toInt()

        // 日付変更があった時に呼ばれる
        val newMonth = if (month < 10) "0${month}" else "$month"
        val newDayOfMonth = if (dayOfMonth < 10) "0${dayOfMonth}" else "$dayOfMonth"

        // TODO:: 変更する時に変更後の情報をDBから取得しておく
        val selectedDay = "$year" + newMonth + newDayOfMonth

        lastDay = selectedDay

        thread {
            // daoのデータ取得処理を呼び出す
            val messageList = getMessageListOfDay(dao, selectedDay)
            val messageTimeList = getMessageTimeListOfDay(dao, selectedDay)

            // TODO:: 変更する時に変更前の情報(Listと日付)をDBに入れる
            messageListAdapter.clear()
            messageListAdapter.addAll(messageList)

            messageTimeListAdapter.clear()
            messageTimeListAdapter.addAll(messageTimeList)

            setRecyclerView()

            updateCalendarEvents(false, lastDay)
        }
    }

    private fun setOnForwardOrPreviousPage() {
        // 前の月選択時
        val calendarDate = materialCalendarView.currentPageDate
        val date: Date = calendarDate.time

        val calendarDayFormat = SimpleDateFormat("yyyyMMdd", Locale.JAPAN)
        val dateString = calendarDayFormat.format(date)

        thread {
            updateCalendarEvents(true, dateString)
        }
    }

    private fun setCalendarEvents(
        eventCalendars: List<Calendar>,
        lastDayCalendarEventDay: Calendar
    ) {
        val events: MutableList<EventDay> = ArrayList()
        events.add(EventDay(lastDayCalendarEventDay, R.drawable.edit_icon_background))
        for (calendar in eventCalendars) {
            events.add(EventDay(calendar, R.drawable.chat_icon_background))
        }
//        events.add(
//            EventDay(
//                calendar,
//                R.drawable.send_button_background,
//                Color.parseColor("#228B22")
//            )
//        )
        materialCalendarView.setEvents(events)
    }
}
