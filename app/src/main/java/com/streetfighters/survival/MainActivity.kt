package com.streetfighters.survival

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.MotionEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        setContentView(ArcadeGameView())
    }
}

private class ArcadeGameView : View(thisContext()) {
    companion object {
        private fun thisContext(): android.content.Context = throw IllegalStateException("Use constructor context")
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var w = 1f
    private var h = 1f
    private var playerX = 0.22f
    private var playerY = 0.78f
    private var hp = 100
    private var score = 0
    private var attacking = false
    private var moveLeft = false
    private var moveRight = false
    private var enemyX = 0.72f
    private var enemyHp = 3
    private var message = "STREET FIGHTERS: SURVIVAL"
    private val tick = object : Runnable {
        override fun run() {
            if (moveLeft) playerX = max(0.08f, playerX - 0.012f)
            if (moveRight) playerX = min(0.92f, playerX + 0.012f)
            if (attacking && kotlin.math.abs(enemyX - playerX) < 0.23f && enemyHp > 0) {
                enemyHp--
                if (enemyHp <= 0) { score += 100; enemyX = 0.78f; enemyHp = 3; message = "NICE HIT! +100" }
            }
            invalidate()
            handler.postDelayed(this, 40)
        }
    }

    constructor(context: android.content.Context) : super(context) {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        handler.post(tick)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    private fun color(c: Int) { paint.color = c }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int, bold: Boolean = true) {
        color(col); paint.textSize = size; paint.typeface = if (bold) Typeface.create("sans-serif-condensed", Typeface.BOLD) else Typeface.DEFAULT
        c.drawText(s, x, y, paint)
    }
    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, col: Int, radius: Float = 0f) {
        color(col); c.drawRoundRect(RectF(l,t,r,b), radius, radius, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        w = width.toFloat(); h = height.toFloat()
        canvas.drawColor(Color.rgb(13, 19, 28))
        // Original neon city alley backdrop
        rect(canvas,0f,0f,w,h,Color.rgb(18,27,38))
        for (i in 0..7) {
            val x = i * w / 7f
            rect(canvas,x, h*.12f, x+w*.085f, h*.70f, if(i%2==0) Color.rgb(27,43,56) else Color.rgb(35,42,53))
            for (j in 0..2) rect(canvas,x+12,h*.2f+j*h*.13f,x+w*.055f,h*.26f+j*h*.13f,Color.rgb(58,79,85),4f)
        }
        rect(canvas,0f,h*.70f,w,h,Color.rgb(45,48,53))
        for(i in 0..12) rect(canvas,i*w/12f,h*.86f,i*w/12f+w*.04f,h*.875f,Color.rgb(93,94,83),3f)
        // HUD
        text(canvas,"STREET FIGHTERS: SURVIVAL",w*.035f,h*.075f,h*.045f,Color.WHITE)
        text(canvas,"SCORE  $score",w*.72f,h*.075f,h*.035f,Color.rgb(190,255,90))
        rect(canvas,w*.035f,h*.105f,w*.24f,h*.135f,Color.DKGRAY,8f)
        rect(canvas,w*.035f,h*.105f,w*(.035f+.205f*hp/100f),h*.135f,Color.rgb(130,232,72),8f)
        text(canvas,"HP",w*.255f,h*.133f,h*.027f,Color.WHITE)
        // Fighter
        drawFighter(canvas,playerX*w,playerY*h,Color.rgb(58,190,130),false)
        if(enemyHp>0) drawFighter(canvas,enemyX*w,playerY*h,Color.rgb(203,91,67),true)
        if(attacking) rect(canvas,playerX*w+if(enemyX>playerX) 25f else -65f,playerY*h-55f,playerX*w+if(enemyX>playerX) 100f else 10f,playerY*h-42f,Color.rgb(195,255,80),8f)
        // Touch controls
        button(canvas,w*.055f,h*.83f,w*.15f,h*.97f,"◀")
        button(canvas,w*.17f,h*.83f,w*.265f,h*.97f,"▶")
        button(canvas,w*.73f,h*.82f,w*.84f,h*.97f,"JUMP")
        button(canvas,w*.86f,h*.80f,w*.97f,h*.98f,"HIT")
        text(canvas,message,w*.37f,h*.18f,h*.035f,Color.rgb(198,255,110))
    }

    private fun drawFighter(c: Canvas, x: Float, y: Float, body: Int, enemy: Boolean) {
        // Original simple arcade fighter silhouette
        rect(c,x-18,y-90,x+18,y-35,body,10f)
        color(Color.rgb(225,181,137)); c.drawCircle(x,y-105,17f,paint)
        rect(c,x-27,y-128,x+20,y-119,Color.rgb(35,30,27),5f)
        rect(c,x-27,y-40,x-8,y+5,Color.rgb(32,42,55),7f)
        rect(c,x+8,y-40,x+27,y+5,Color.rgb(32,42,55),7f)
        rect(c,x-38,y-82,x-20,y-55,body,7f)
        rect(c,x+20,y-82,x+40,y-55,body,7f)
        if(enemy) text(c,"!",x-5,y-145,24f,Color.YELLOW)
    }
    private fun button(c: Canvas,l:Float,t:Float,r:Float,b:Float,label:String) {
        rect(c,l,t,r,b,Color.argb(190,26,42,53),18f)
        paint.style=Paint.Style.STROKE; paint.strokeWidth=3f; color(Color.rgb(183,245,88)); c.drawRoundRect(RectF(l,t,r,b),18f,18f,paint); paint.style=Paint.Style.FILL
        text(c,label,l+(r-l)*.25f,t+(b-t)*.62f,(b-t)*.32f,Color.WHITE)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x=event.x/width; val y=event.y/height
        when(event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                moveLeft = y>.80f && x<.16f
                moveRight = y>.80f && x in .16f.. .29f
                attacking = y>.78f && x>.84f
                if(y>.78f && x in .70f.. .85f) playerY=.73f
                else playerY=.78f
                invalidate(); return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { moveLeft=false; moveRight=false; attacking=false; playerY=.78f; return true }
        }
        return true
    }
}
