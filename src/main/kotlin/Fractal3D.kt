import org.lwjgl.glfw.GLFW.*
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11.*

fun main() {
    println("GLFW version: " + glfwGetVersionString())
    glfwInit()
    glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE)
    val window = glfwCreateWindow(800, 600, "Kotlin 3D Fractal", 0, 0)
    glfwMakeContextCurrent(window)
    GL.createCapabilities()
    
    glEnable(GL_DEPTH_TEST)
    glEnable(GL_LIGHTING)
    glEnable(GL_LIGHT0)
    glEnable(GL_COLOR_MATERIAL)
    glColorMaterial(GL_FRONT_AND_BACK, GL_AMBIENT_AND_DIFFUSE)
    
    // Set up light
    glLightfv(GL_LIGHT0, GL_POSITION, floatArrayOf(5f, 5f, 5f, 1f))
    glLightfv(GL_LIGHT0, GL_AMBIENT, floatArrayOf(0.2f, 0.2f, 0.2f, 1f))
    glLightfv(GL_LIGHT0, GL_DIFFUSE, floatArrayOf(0.8f, 0.8f, 0.8f, 1f))
    
    // Set up projection matrix
    glMatrixMode(GL_PROJECTION)
    glLoadIdentity()
    val aspect = 800f / 600f
    val fov = 45f * Math.PI.toFloat() / 180f
    val near = 0.1f
    val far = 100f
    val f = 1f / Math.tan((fov / 2f).toDouble()).toFloat()
    glFrustum((-near * aspect / f).toDouble(), (near * aspect / f).toDouble(), (-near / f).toDouble(), (near / f).toDouble(), near.toDouble(), far.toDouble())
    
    // Set up modelview matrix
    glMatrixMode(GL_MODELVIEW)
    glLoadIdentity()

    glfwShowWindow(window)

    while (!glfwWindowShouldClose(window)) {
        glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
        glClearColor(0.1f, 0.1f, 0.2f, 1f)

        val t = glfwGetTime().toFloat()

        glPushMatrix()
        glTranslatef(0f, 0f, -8f)
        glRotatef(t * 15f, 1f, 1f, 0.5f)

        drawFractal(0f, 0f, 0f, 0.5f, 3)

        glPopMatrix()

        glfwSwapBuffers(window)
        glfwPollEvents()
    }

    glfwTerminate()
}

fun drawCube(size: Float) {
    glBegin(GL_QUADS)

    // Front face (Z = +size)
    glColor3f(0.2f, 0.6f, 1f)
    glNormal3f(0f, 0f, 1f)
    glVertex3f(-size, -size, size)
    glVertex3f(size, -size, size)
    glVertex3f(size, size, size)
    glVertex3f(-size, size, size)

    // Back face (Z = -size)
    glColor3f(0.8f, 0.2f, 1f)
    glNormal3f(0f, 0f, -1f)
    glVertex3f(-size, -size, -size)
    glVertex3f(-size, size, -size)
    glVertex3f(size, size, -size)
    glVertex3f(size, -size, -size)

    // Top face (Y = +size)
    glColor3f(0.2f, 1f, 0.8f)
    glNormal3f(0f, 1f, 0f)
    glVertex3f(-size, size, -size)
    glVertex3f(-size, size, size)
    glVertex3f(size, size, size)
    glVertex3f(size, size, -size)

    // Bottom face (Y = -size)
    glColor3f(0.2f, 1f, 0.4f)
    glNormal3f(0f, -1f, 0f)
    glVertex3f(-size, -size, -size)
    glVertex3f(size, -size, -size)
    glVertex3f(size, -size, size)
    glVertex3f(-size, -size, size)

    // Right face (X = +size)
    glColor3f(1f, 0.4f, 0.2f)
    glNormal3f(1f, 0f, 0f)
    glVertex3f(size, -size, -size)
    glVertex3f(size, -size, size)
    glVertex3f(size, size, size)
    glVertex3f(size, size, -size)

    // Left face (X = -size)
    glColor3f(1f, 0.8f, 0.2f)
    glNormal3f(-1f, 0f, 0f)
    glVertex3f(-size, -size, -size)
    glVertex3f(-size, size, -size)
    glVertex3f(-size, size, size)
    glVertex3f(-size, -size, size)

    glEnd()
}

fun drawFractal(x: Float, y: Float, z: Float, size: Float, depth: Int) {
    if (depth == 0) return

    glPushMatrix()
    glTranslatef(x, y, z)
    
    // Color based on depth
    val colorIntensity = depth / 4.0f
    glColor3f(colorIntensity, 0.8f * colorIntensity, 1f * colorIntensity)
    drawCube(size)
    glPopMatrix()

    val s = size * 0.5f
    val offset = size * 1.5f

    // Create a more complex fractal pattern
    // Corner positions for Sierpinski-like fractal
    drawFractal(x + offset, y + offset, z + offset, s, depth - 1)
    drawFractal(x + offset, y + offset, z - offset, s, depth - 1)
    drawFractal(x + offset, y - offset, z + offset, s, depth - 1)
    drawFractal(x + offset, y - offset, z - offset, s, depth - 1)
    drawFractal(x - offset, y + offset, z + offset, s, depth - 1)
    drawFractal(x - offset, y + offset, z - offset, s, depth - 1)
    drawFractal(x - offset, y - offset, z + offset, s, depth - 1)
    drawFractal(x - offset, y - offset, z - offset, s, depth - 1)
    
    // Add some intermediate positions for more complexity
    if (depth > 2) {
        val midOffset = size * 0.75f
        drawFractal(x + midOffset, y, z, s * 0.7f, depth - 1)
        drawFractal(x - midOffset, y, z, s * 0.7f, depth - 1)
        drawFractal(x, y + midOffset, z, s * 0.7f, depth - 1)
        drawFractal(x, y - midOffset, z, s * 0.7f, depth - 1)
        drawFractal(x, y, z + midOffset, s * 0.7f, depth - 1)
        drawFractal(x, y, z - midOffset, s * 0.7f, depth - 1)
    }
}