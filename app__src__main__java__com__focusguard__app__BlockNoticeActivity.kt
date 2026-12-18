package com.focusguard.app
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.content.Intent
import android.net.Uri

class BlockNoticeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reason = intent.getStringExtra("reason") ?: "Take a mindful pause"
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48,48,48,48)
            setBackgroundColor(Color.rgb(9,13,24))
        }
        fun label(text:String,size:Float,color:Int,bold:Boolean=false) = TextView(this).apply {
            this.text=text; textSize=size; setTextColor(color); gravity=Gravity.CENTER
            if(bold) setTypeface(null,1); setPadding(0,16,0,16)
        }
        box.addView(label("FOCUSGUARD",14f,Color.rgb(116,240,192),true))
        box.addView(label(reason,26f,Color.WHITE,true))
        box.addView(label("Your attention is worth protecting. Choose one small useful action.",16f,Color.LTGRAY))
        val btn=Button(this).apply { text="ABHI NAHI"; setOnClickListener { finish() } }
        box.addView(btn)
        setContentView(box)
    }
}
