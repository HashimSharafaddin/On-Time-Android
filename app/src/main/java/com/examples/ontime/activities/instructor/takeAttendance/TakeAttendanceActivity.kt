package com.examples.ontime.activities.instructor.takeAttendance

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.ViewModelProvider
import com.examples.ontime.nerwork.utils.ConnectionDetails
import com.examples.ontime.util.Constants
import com.examples.ontime.R
import com.examples.ontime.util.Utils
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.databinding.ActivityTakeAttendanceBinding
import com.examples.ontime.event.ClientMessageEvent
import com.examples.ontime.event.NewClientEnterEvent
import com.examples.ontime.nerwork.client.ClientMessage.MessageCodes
import com.examples.ontime.nerwork.server.APManager
import com.examples.ontime.nerwork.server.DefaultFailureListener
import com.examples.ontime.nerwork.server.HotspotServer.PORT_NUMBER
import com.examples.ontime.repository.db.tables.InstructorClasses
import com.examples.ontime.repository.db.tables.LectureAttendance
import com.examples.ontime.repository.db.tables.Lectures
import com.examples.ontime.util.CommonMethods
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException


@SuppressLint("LongLogTag")
class TakeAttendanceActivity : BaseActivity()  {

    lateinit var binding: ActivityTakeAttendanceBinding
    var mViewModel: TakeAttendanceViewModel? = null
    var classInfo: InstructorClasses? = null
    private val TAG = "com.examples.smartattendance.activities.instructor.takeAttendance"
    var lectureCode : String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTakeAttendanceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initToolbar(getString(R.string.take_att))
        getInstructorData()
        getIntentData()
        initListeners()
    }



    override
    fun getViewModel(): TakeAttendanceViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(TakeAttendanceViewModel::class.java)
        return mViewModel
    }


    private fun initToolbar(title: String?) {
        setSupportActionBar(binding.toolbar)
        supportActionBar!!.setDisplayUseLogoEnabled(false)
        supportActionBar!!.setDisplayShowTitleEnabled(false)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.setDisplayShowHomeEnabled(true)
        supportActionBar!!.title = title
        binding.toolbar.navigationIcon = ResourcesCompat.getDrawable(context.resources, R.drawable.ic_arrow_back, null);
        binding.toolbar.title = title
        binding.toolbar.setNavigationOnClickListener { finish() }
    }


    private fun getIntentData(){
        var classId = intent.getStringExtra("class_id")
        getDetailsOfClass(classId)
    }


    private fun getDetailsOfClass(id: String?){
        viewModel!!.getClassDetails(id).observe(this) { details : InstructorClasses? ->
            if (details!=null){
              classInfo = details
            }
        }
    }




    private fun initListeners(){

        binding.btQrCode.setOnClickListener {
            if (classInfo!=null){
                requestMultiplePermissions.launch(
                    arrayOf(
                        android.Manifest.permission.NEARBY_WIFI_DEVICES,
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
        }


        binding.btnFinish.setOnClickListener {
            finish()
            val intent = Intent(this, AttendanceResultActivity::class.java)
            intent.putExtra("lec_code", lectureCode)
            startActivity(intent)
        }

    }



    private fun createNewLecture(){
        var lectures  = Lectures()
        lectureCode = "${CommonMethods.getDeviceDateAsNumbers()}_${classInfo!!.classId}"
        lectures.lecCode = lectureCode
        lectures.classId = classInfo!!.classId
        lectures.classRoomNo = classInfo!!.classroomNo
        lectures.subjectCode = classInfo!!.subjectCode
        lectures.subjectName = classInfo!!.subjectName
        lectures.lecInstructorId = instructorData!!.instructorId
        lectures.postFlag = 0
        lectures.lecDate = CommonMethods.getDeviceDateSQL()


        viewModel!!.insertNewLecture(lectures)
        observeAttendedStudentsCount(lectureCode)
    }

    private fun observeAttendedStudentsCount(code : String){
        viewModel!!.getTakenAttendanceCount(code).observe(this) { stdCount : String ->
            binding.connectedDevicesTextView.text = "Number of attendees (${stdCount})"
        }
    }



    private val requestMultiplePermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            permissions ->
            permissions.entries.forEach {
                Log.d(TAG, "${it.key} = ${it.value}")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (it.key == "android.permission.NEARBY_WIFI_DEVICES" && !it.value) {
                        Toast.makeText(this, "Please allow nearby permission", Toast.LENGTH_LONG).show()
                    }
                    else {
                        enableHotspot()
                    }
                }

                else {
                    if (it.key == "android.permission.ACCESS_FINE_LOCATION" && !it.value) {
                        Toast.makeText(this, "Please allow nearby permission", Toast.LENGTH_LONG).show()
                    } else {
                        enableHotspot()
                    }
                }
            }
        }



    private fun enableHotspot() {
        Log.d(TAG, "enableHotspot()")
        val apManager = APManager.getApManager(this)
//        val failureListener = DefaultFailureListener(this)


        apManager.turnOnHotspot(this, { ssid, password ->
            Log.d(TAG, "ssid $ssid password : $password")
//            val qrCode = generateQRCode(ssid, password)
//            binding.imgQrCode.setImageBitmap(qrCode)

            UpDateQRcode(ssid,password)

            createNewLecture()
            binding.btQrCode.visibility = View.GONE
            binding.btnFinish.visibility = View.VISIBLE

        },
            DefaultFailureListener(this)
        )


    }








    private fun bulidString(ip: String, ssid: String, password: String, port: Int): String? {
        var json: JSONObject? = null
        var result: String? = null
        try {
            json = JSONObject()
            json.put(Constants.KEY_IP, ip)
            json.put(Constants.KEY_SSID, ssid)
            json.put(Constants.KEY_PASSWORD, password)
            json.put(Constants.KEY_SERVER_PORT, port)
            result = json.toString()
        }
        catch (e: JSONException) {
            e.printStackTrace()
        }
        return result
    }



    @Throws(WriterException::class)
    fun generateQRCode(qrCodeContent: String): Bitmap? {
//        Log.d(TAG, "generateQRCode() ssid : ${ssid} password : ${password}")
//        binding.tvSSid.text = "SSID : ${ssid}"
//        binding.tvPassword.text = "Password : ${password}"

        val qrCodeCanvas: BitMatrix
        val size = 1000 //pixels

        qrCodeCanvas = MultiFormatWriter().encode(
            qrCodeContent,
            BarcodeFormat.QR_CODE,
            size, size)
        val w = qrCodeCanvas.width
        val h = qrCodeCanvas.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val offset = y * w
            for (x in 0 until w) {
                pixels[offset + x] = if (qrCodeCanvas[x, y]) Color.BLACK else Color.WHITE
            }
        }
        val qrBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        qrBitmap.setPixels(pixels, 0, w, 0, 0, w, h)
        return qrBitmap
    }


    private fun UpDateQRcode(ssid: String, password: String) {
        try {
            val connectionDetails = ConnectionDetails.getInstance()
//            val SSID = connectionDetails.ssid
            val SSID = ssid
            val PASSWORD = password
//            val PASSWORD = connectionDetails.password
            val IP = Utils.getHotspotOwnerIP(this)
//            val IP = connectionDetails.ip
            val PORT = PORT_NUMBER
//            val PORT = connectionDetails.port
            logd("$SSID $PASSWORD $IP $PORT")
            binding.tvSSid.text = String.format(
                "SSID : %s\nPASSWORD : %s\nIP : %s\nPORT : %d",
                SSID,
                PASSWORD,
                IP,
                PORT
            )
            if (SSID != null && PASSWORD != null && IP != "" && IP != null && PORT != -1) {
                val qrString = bulidString(IP, SSID, PASSWORD, PORT)




//                val bitMatrix = Utils.generateQRCodeImage(qrString, 400, 400)
//                val height = bitMatrix.height
//                val width = bitMatrix.width
//                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
                val bmp = generateQRCode(qrString!!)
//                for (x in 0 until width) {
//                    for (y in 0 until height) {
//                        bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
//                    }
//                }
                binding.imgQrCode.setImageBitmap(bmp)
            } else {
                makeToast("Something went wrong..try again")
//                finish()
            }
        } catch (e: WriterException) {
            e.printStackTrace()
            logd(e.toString())
            makeToast(e.toString())
        } catch (e: IOException) {
            e.printStackTrace()
            logd(e.toString())
            makeToast(e.toString())
        }
    }

    private fun logd(logMessage: String) {
        var logMessage: String? = logMessage
        if (logMessage == null) logMessage = "Null"
        Log.d(TAG, logMessage)
    }



///////////////////////////////////////////////////////////////////////////////////

    private fun saveNewStudentToLecture(studentId:String , academicNo:String, cId:String){
        val student  = LectureAttendance()
        student.lecCode = lectureCode
        student.classId = cId
//        student.classId = classInfo!!.classId
        student.studentId = studentId
        student.studentAcademicNo = academicNo
        student.lecInstructorId = instructorData!!.instructorId
        student.date = CommonMethods.getDateWithTime()

        viewModel!!.insertStudentToLecture(student)
    }


    @Subscribe
    fun clientMessageEvent(event: ClientMessageEvent?) {
        runOnUiThread {

            if (event!!.clientMessage.messageType==MessageCodes.SubmitPresent.value){
                extractStudentDataFromMessage(event.clientMessage!!.message)
            } else {
                Toast.makeText(applicationContext, "Message: ${event?.clientMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun extractStudentDataFromMessage(message :String){
        val inputString = "class_id=123&user_id=893&academic_no=245"

        val parts: List<String> = message.split("&")

        var class_id: String? = null
        var user_id: String? = null
        var academic_no: String? = null

        for (part in parts) {
            val keyValue = part.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            if (keyValue.size == 2) {
                val key = keyValue[0]
                val value = keyValue[1]
                when (key) {
                    "class_id" -> class_id = value
                    "user_id" -> user_id = value
                    "academic_no" -> academic_no = value
                }
            }
        }

        if (class_id != null && user_id != null && academic_no != null) {
            saveNewStudentToLecture(user_id, academic_no, class_id)
        }
//        else { }

    }




    @Subscribe
    fun enterClientEvent(event: NewClientEnterEvent?) {
        runOnUiThread {
            Toast.makeText(applicationContext," New client has entered : ", Toast.LENGTH_SHORT).show()
        }
    }


    override
    fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this)
    }

    override
    fun onStop() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onStop()
    }



}