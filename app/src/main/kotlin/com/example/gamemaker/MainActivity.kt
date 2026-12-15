package com.example.gamemaker

import android.os.Bundle
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var editor: EditText
    private lateinit var preview: WebView
    private lateinit var mode: Spinner

    private val code2d = """const canvas = document.getElementById('game');
const ctx = canvas.getContext('2d');
let x = 150, y = 110, dx = 3;
function update() {
  x += dx; if (x < 20 || x > 280) dx *= -1;
  ctx.fillStyle = '#0f172a'; ctx.fillRect(0, 0, 320, 240);
  ctx.fillStyle = '#38bdf8'; ctx.beginPath(); ctx.arc(x, y, 24, 0, Math.PI * 2); ctx.fill();
  ctx.fillStyle = '#fff'; ctx.font = '16px sans-serif'; ctx.fillText('2D Canvas Demo', 12, 25);
  requestAnimationFrame(update);
}
update();"""

    private val code3d = """const gl = document.getElementById('game').getContext('webgl');
if (!gl) throw new Error('อุปกรณ์นี้ไม่รองรับ WebGL');
const vs = `attribute vec3 p; uniform mat4 m; void main(){gl_Position=m*vec4(p,1.0);}`;
const fs = `precision mediump float; uniform float t; void main(){gl_FragColor=vec4(0.2+0.5*sin(t),0.7,1.0,1.0);}`;
function shader(type, source) { const s=gl.createShader(type); gl.shaderSource(s,source); gl.compileShader(s); return s; }
const program=gl.createProgram(); gl.attachShader(program,shader(gl.VERTEX_SHADER,vs)); gl.attachShader(program,shader(gl.FRAGMENT_SHADER,fs)); gl.linkProgram(program); gl.useProgram(program);
const vertices=new Float32Array([-1,-1,-1,1,-1,-1,1,1,-1,-1,1,-1,-1,-1,1,1,-1,1,1,1,1,-1,1,1]);
const indices=new Uint16Array([0,1,2,0,2,3,4,6,5,4,7,6,0,4,5,0,5,1,2,6,7,2,7,3,0,3,7,0,7,4,1,5,6,1,6,2]);
const vb=gl.createBuffer(); gl.bindBuffer(gl.ARRAY_BUFFER,vb); gl.bufferData(gl.ARRAY_BUFFER,vertices,gl.STATIC_DRAW);
const ib=gl.createBuffer(); gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER,ib); gl.bufferData(gl.ELEMENT_ARRAY_BUFFER,indices,gl.STATIC_DRAW);
const loc=gl.getAttribLocation(program,'p'); gl.enableVertexAttribArray(loc); gl.vertexAttribPointer(loc,3,gl.FLOAT,false,0,0);
const mloc=gl.getUniformLocation(program,'m'), tloc=gl.getUniformLocation(program,'t');
function render(t){ const a=t/1000, c=Math.cos(a), s=Math.sin(a); const m=new Float32Array([c,0,s,0,s*.5,1,c*.5,0,-s,0,c,0,0,0,0.25,1]); gl.viewport(0,0,320,240); gl.clearColor(.03,.05,.12,1); gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT); gl.enable(gl.DEPTH_TEST); gl.uniformMatrix4fv(mloc,false,m); gl.uniform1f(tloc,a); gl.drawElements(gl.TRIANGLES,36,gl.UNSIGNED_SHORT,0); requestAnimationFrame(render); }
render(0);"""

    private fun codeForMode(position: Int): String {
        if (position == 0) return code2d
        return assets.open("cube_runner_3d.html").bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        editor = findViewById(R.id.codeEditor)
        preview = findViewById(R.id.preview)
        mode = findViewById(R.id.modeSpinner)
        mode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("2D Canvas", "3D WebGL"))
        editor.setText(codeForMode(0))
        preview.settings.javaScriptEnabled = true
        preview.settings.domStorageEnabled = true
        findViewById<Button>(R.id.runButton).setOnClickListener { runCode() }
        findViewById<Button>(R.id.resetButton).setOnClickListener { editor.setText(codeForMode(mode.selectedItemPosition)) }
        mode.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                editor.setText(codeForMode(position))
            }
        })
        runCode()
    }

    private fun runCode() {
        val code = editor.text.toString()
        val html = if (code.trimStart().startsWith("<!DOCTYPE", ignoreCase = true)) {
            code
        } else {
            val safeCode = code.replace("</script>", "<\\/script>")
            """<!doctype html><html><meta name="viewport" content="width=device-width"><style>html,body{margin:0;background:#020617;height:100%;display:grid;place-items:center}canvas{width:100%;max-width:360px}</style><body><canvas id="game" width="320" height="240"></canvas><script>try{$safeCode}catch(e){document.body.innerHTML='<pre style="color:#fca5a5;padding:12px">'+e+'</pre>'}</script></body></html>"""
        }
        preview.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        Toast.makeText(this, "เริ่มรันโหมด ${mode.selectedItem}", Toast.LENGTH_SHORT).show()
    }
}
