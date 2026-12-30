package com.gesturex
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.abs

/** User-enabled overlay and screen gesture bridge. It does not inspect screen contents. */
class GestureAccessibilityService : AccessibilityService() {
    private var wm: WindowManager? = null
    private var pointer: Dot? = null
    private var lastX=0f; private var lastY=0f; private var pinching=false; private var lastTap=0L
    override fun onServiceConnected() { super.onServiceConnected(); active=this; wm=getSystemService(WINDOW_SERVICE) as WindowManager }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
    fun move(nx:Float, ny:Float, pinch:Float) {
        val m=resources.displayMetrics
        val x=(nx*m.widthPixels).coerceIn(2f,m.widthPixels-2f); val y=(ny*m.heightPixels).coerceIn(2f,m.heightPixels-2f)
        drawPointer(x,y)
        val down=pinch<0.62f; val now=System.currentTimeMillis()
        if(down && !pinching && now-lastTap>350L){ touch(x,y,70); lastTap=now }
        else if(down && pinching && abs(x-lastX)+abs(y-lastY)>20f) touch(lastX,lastY,x,y,100)
        lastX=x; lastY=y; pinching=down
    }
    private fun drawPointer(x:Float,y:Float) {
        val manager=wm?:return
        var v=pointer
        if(v==null){ v=Dot(this); val p=WindowManager.LayoutParams(36,36,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.START}
            runCatching{manager.addView(v,p)}.onFailure{return}; pointer=v }
        val p=v.layoutParams as? WindowManager.LayoutParams?:return
        p.x=(x-18).toInt(); p.y=(y-18).toInt(); runCatching{manager.updateViewLayout(v,p)}
    }
    private fun touch(x:Float,y:Float,d:Long) { touch(x,y,x+1,y+1,d) }
    private fun touch(x1:Float,y1:Float,x2:Float,y2:Float,d:Long) {
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.N)return
        val path=Path().apply{moveTo(x1,y1);lineTo(x2,y2)}
        dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,d)).build(),null,null)
    }
    fun hide(){ pointer?.let{runCatching{wm?.removeView(it)}}; pointer=null; pinching=false }
    override fun onDestroy(){hide();if(active===this)active=null;super.onDestroy()}
    private class Dot(c:android.content.Context):View(c){
        private val p=Paint(3).apply{color=0xFFFFD54F.toInt()}
        override fun onDraw(c:Canvas){c.drawCircle(width/2f,height/2f,11f,p);p.style=Paint.Style.STROKE;p.strokeWidth=3f;p.color=0xFF202020.toInt();c.drawCircle(width/2f,height/2f,11f,p);p.style=Paint.Style.FILL}
    }
    companion object {
        @Volatile private var active:GestureAccessibilityService?=null
        fun isConnected()=active!=null
        fun updatePointer(x:Float,y:Float,pinch:Float){active?.move(x,y,pinch)}
        fun hidePointer(){active?.hide()}
        fun scroll(up:Boolean)=active?.scrollScreen(up)?:false
        fun goHome()=active?.performGlobalAction(GLOBAL_ACTION_HOME)?:false
        fun goBack()=active?.performGlobalAction(GLOBAL_ACTION_BACK)?:false
    }
    private fun scrollScreen(up:Boolean):Boolean{
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.N)return false
        val m=resources.displayMetrics;val x=m.widthPixels*.5f
        val a=if(up)m.heightPixels*.78f else m.heightPixels*.28f;val b=if(up)m.heightPixels*.28f else m.heightPixels*.78f
        val path=Path().apply{moveTo(x,a);lineTo(x,b)}
        return dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,350)).build(),null,null)
    }
}
