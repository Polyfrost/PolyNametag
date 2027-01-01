package org.polyfrost.polynametag.client

//? if > 1.8.9 {
import net.minecraft.util.Mth
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.max
import kotlin.math.min

object FireNametagOffset {
    private const val FLAME_DEPTH_PER_WIDTH = 1.4F * 0.3F
    private const val CLEARANCE = 0.2F
    private const val MAX_SHIFT_FACTOR = 2.0F
    private const val MIN_SCALE = 0.25F

    private val position = Vector3f()
    private val flameNormal = Vector3f()
    private val flameRotation = Quaternionf()

    @JvmStatic
    fun apply(pose: Matrix4f, entityWidth: Float, cameraOrientation: Quaternionf) {
        if (!PolyNametagConfig.isEnabled || pose.properties() and Matrix4fc.PROPERTY_TRANSLATION.toInt() == 0) return

        val distance = pose.getTranslation(position).length()
        if (distance == 0.0F) return

        Mth.rotationAroundAxis(Mth.Y_AXIS, cameraOrientation, flameRotation).transform(flameNormal.set(0.0F, 0.0F, 1.0F))
        val depth = -flameNormal.dot(position)
        val needed = entityWidth * FLAME_DEPTH_PER_WIDTH + CLEARANCE
        val maxShift = needed * MAX_SHIFT_FACTOR
        val shift = if (depth > 0.0F) min(distance * needed / depth, maxShift) else maxShift
        pose.scaleLocal(max(1.0F - shift / distance, MIN_SCALE))
    }
}
//?} else {
/*import net.minecraft.client.Minecraft
import net.minecraft.client.render.platform.GlStateManager
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object FireNametagOffset {
    private const val FLAME_DEPTH_PER_WIDTH = 1.4F * 0.3F
    private const val CLEARANCE = 0.2F
    private const val MAX_SHIFT_FACTOR = 2.0F
    private const val MIN_SCALE = 0.25F

    private val cameraMatrix = BufferUtils.createFloatBuffer(16)

    fun captureCamera() {
        GlStateManager.getFloat(GL11.GL_MODELVIEW_MATRIX, cameraMatrix)
    }

    fun draw(x: Float, y: Float, z: Float, entityWidth: Float, task: Runnable) {
        val eyeX = eye(0, x, y, z, 1.0F)
        val eyeY = eye(1, x, y, z, 1.0F)
        val eyeZ = eye(2, x, y, z, 1.0F)
        val distance = sqrt(eyeX * eyeX + eyeY * eyeY + eyeZ * eyeZ)
        if (distance == 0.0F) {
            task.run()
            return
        }

        val yaw = Math.toRadians(Minecraft.getInstance().entityRenderDispatcher.cameraYaw.toDouble())
        val flameX = -sin(yaw).toFloat()
        val flameZ = cos(yaw).toFloat()
        val depth = eyeX * eye(0, flameX, 0.0F, flameZ, 0.0F) +
            eyeY * eye(1, flameX, 0.0F, flameZ, 0.0F) +
            eyeZ * eye(2, flameX, 0.0F, flameZ, 0.0F)
        val needed = entityWidth * FLAME_DEPTH_PER_WIDTH + CLEARANCE
        val maxShift = needed * MAX_SHIFT_FACTOR
        val shift = if (depth > 0.0F) min(distance * needed / depth, maxShift) else maxShift
        val scale = max(1.0F - shift / distance, MIN_SCALE)

        GlStateManager.pushMatrix()
        GlStateManager.loadIdentity()
        GlStateManager.scalef(scale, scale, scale)
        GlStateManager.multMatrix(cameraMatrix)
        try {
            task.run()
        } finally {
            GlStateManager.popMatrix()
        }
    }

    private fun eye(row: Int, x: Float, y: Float, z: Float, w: Float): Float =
        cameraMatrix[row] * x + cameraMatrix[row + 4] * y + cameraMatrix[row + 8] * z + cameraMatrix[row + 12] * w
}
*///?}
