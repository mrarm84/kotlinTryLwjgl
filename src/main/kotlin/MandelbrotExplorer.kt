import org.lwjgl.glfw.GLFW.*
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11.*

fun main() {
    println("GLFW version: " + glfwGetVersionString())
    glfwInit()
    val window = glfwCreateWindow(800, 600, "Kotlin Mandelbrot Explorer", 0, 0)
    glfwMakeContextCurrent(window)
    GL.createCapabilities()
    
    // Mouse position tracking
    var mouseX = 0.0
    var mouseY = 0.0
    var zoom = 1.0
    var centerX = -0.5
    var centerY = 0.0
    
    // Set up mouse callback
    glfwSetCursorPosCallback(window) { _, x, y ->
        mouseX = x
        mouseY = y
    }
    
    // Set up scroll callback for zoom
    glfwSetScrollCallback(window) { _, _, yOffset ->
        zoom *= if (yOffset > 0) 0.9 else 1.1
        zoom = zoom.coerceIn(0.001, 1000.0)
    }
    
    // Set up mouse button callback for panning
    glfwSetMouseButtonCallback(window) { _, button, action, _ ->
        if (button == GLFW_MOUSE_BUTTON_LEFT && action == GLFW_PRESS) {
            // Convert mouse position to fractal coordinates
            val fractalX = (mouseX / 800.0 - 0.5) * 4.0 / zoom + centerX
            val fractalY = (mouseY / 600.0 - 0.5) * 3.0 / zoom + centerY
            centerX = fractalX
            centerY = fractalY
        }
    }

    while (!glfwWindowShouldClose(window)) {
        glClear(GL_COLOR_BUFFER_BIT)
        glClearColor(0f, 0f, 0f, 1f)
        
        // Set up 2D projection
        glMatrixMode(GL_PROJECTION)
        glLoadIdentity()
        glOrtho(0.0, 800.0, 600.0, 0.0, -1.0, 1.0)
        glMatrixMode(GL_MODELVIEW)
        glLoadIdentity()

        drawMandelbrot(centerX, centerY, zoom)

        glfwSwapBuffers(window)
        glfwPollEvents()
    }

    glfwTerminate()
}

fun drawMandelbrot(centerX: Double, centerY: Double, zoom: Double) {
    val width = 800
    val height = 600
    val maxIterations = 100
    
    glBegin(GL_POINTS)
    
    for (px in 0 until width) {
        for (py in 0 until height) {
            // Convert pixel coordinates to complex plane
            val x0 = (px / width.toDouble() - 0.5) * 4.0 / zoom + centerX
            val y0 = (py / height.toDouble() - 0.5) * 3.0 / zoom + centerY
            
            var x = 0.0
            var y = 0.0
            var iteration = 0
            
            // Mandelbrot iteration
            while (x * x + y * y <= 4.0 && iteration < maxIterations) {
                val xTemp = x * x - y * y + x0
                y = 2.0 * x * y + y0
                x = xTemp
                iteration++
            }
            
            // Color based on iteration count
            if (iteration == maxIterations) {
                glColor3f(0f, 0f, 0f) // Black for points in the set
            } else {
                // Create colorful gradient
                val hue = iteration / maxIterations.toDouble()
                val rgb = hsvToRgb(hue, 1.0, 1.0)
                glColor3f(rgb[0], rgb[1], rgb[2])
            }
            
            glVertex2f(px.toFloat(), py.toFloat())
        }
    }
    
    glEnd()
}

fun hsvToRgb(h: Double, s: Double, v: Double): FloatArray {
    val c = v * s
    val x = c * (1 - Math.abs((h * 6) % 2 - 1))
    val m = v - c
    
    var r = 0.0
    var g = 0.0
    var b = 0.0
    
    when {
        h < 1.0/6.0 -> { r = c; g = x; b = 0.0 }
        h < 2.0/6.0 -> { r = x; g = c; b = 0.0 }
        h < 3.0/6.0 -> { r = 0.0; g = c; b = x }
        h < 4.0/6.0 -> { r = 0.0; g = x; b = c }
        h < 5.0/6.0 -> { r = x; g = 0.0; b = c }
        else -> { r = c; g = 0.0; b = x }
    }
    
    return floatArrayOf(
        ((r + m) * 255).toFloat() / 255,
        ((g + m) * 255).toFloat() / 255,
        ((b + m) * 255).toFloat() / 255
    )
}