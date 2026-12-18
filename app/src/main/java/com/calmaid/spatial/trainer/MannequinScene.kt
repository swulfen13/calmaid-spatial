package com.calmaid.spatial.trainer

import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/**
 * Code-built CPR practice mannequin (Spatial SDK primitives, no external model needed).
 *
 * Local frame of [root] (meters): the mannequin lies on its back along X (head at -X),
 * chest facing +Y. The whole group is tilted toward the viewer so the chest and the
 * hand-position marker are visible from a normal standing/sitting view.
 */
class MannequinScene {
    val root = Entity().apply { setName("MannequinRoot") }

    /** Torso entity: the push target. Moves down briefly on every compression. */
    lateinit var chest: Entity
        private set

    /** Red patch on the lower half of the breastbone: where the heel of the hand goes. */
    lateinit var handMarker: Entity
        private set

    /** Pulsing ring around the marker, driven by the 110 / min metronome. */
    lateinit var pulseRing: Entity
        private set

    /** Quiz targets for "tap the right spot" (learn mode), keyed by spot id. */
    val spots = mutableMapOf<String, Entity>()

    private val ownedMaterials = mutableListOf<Material>()

    fun build(): Entity {
        val skin = pbr(Color4(0.86f, 0.80f, 0.74f, 1f), roughness = 0.75f)
        val shirt = pbr(Color4(0.36f, 0.52f, 0.66f, 1f), roughness = 0.85f) // --no blue, muted
        val mat = pbr(Color4(0.12f, 0.44f, 0.40f, 1f), roughness = 0.95f) // --primary teal
        val red = unlit(Color4(0.71f, 0.14f, 0.09f, 1f)) // --danger
        val ring = unlit(Color4(0.75f, 0.22f, 0.17f, 0.45f), BlendingMode.TRANSPARENT)
        val spotMat = unlit(Color4(1f, 1f, 1f, 0.6f), BlendingMode.TRANSPARENT) // visible in learn mode

        // Tilt the lying mannequin ~40° toward the viewer (+Z); scaled to sit just in front of the panel.
        root.components.set(TransformComponent(Vector3(-0.07f, 0f, 0.04f), EulerAngles(40f, 0f, 0f), Vector3(ROOT_SCALE, ROOT_SCALE, ROOT_SCALE)))

        add(ModelEntity(MeshResource.createBox(Vector3(1.0f, 0.02f, 0.46f), 0.01f), mat), Vector3(0f, -0.085f, 0f), "Mat")

        chest = add(ModelEntity(MeshResource.createBox(Vector3(0.40f, 0.13f, 0.30f), 0.05f), shirt), Vector3(-0.02f, 0f, 0f), "Chest")
        add(ModelEntity(MeshResource.createBox(Vector3(0.24f, 0.11f, 0.27f), 0.045f), shirt), Vector3(0.30f, -0.01f, 0f), "Belly")
        add(ModelEntity(MeshResource.createBox(Vector3(0.07f, 0.07f, 0.09f), 0.02f), skin), Vector3(-0.255f, 0f, 0f), "Neck")
        add(ModelEntity(MeshResource.createSphere(0.10f), skin), Vector3(-0.37f, 0.01f, 0f), "Head")
        for (side in listOf(-1f, 1f)) {
            add(ModelEntity(MeshResource.createBox(Vector3(0.44f, 0.065f, 0.075f), 0.03f), skin), Vector3(0.06f, -0.03f, side * 0.195f), "Arm")
        }

        // Hand position: center of the chest, lower half of the breastbone.
        handMarker = ModelEntity(MeshResource.createBox(Vector3(0.085f, 0.006f, 0.07f), 0.003f), red).also {
            it.setName("HandMarker")
            it.components.set(TransformComponent(Vector3(0.03f, 0.068f, 0f), EulerAngles(0f, 0f, 0f), Vector3(1f, 1f, 1f)))
            chest.addChild(it)
        }
        pulseRing = ModelEntity(MeshResource.createSphere(0.5f), ring).also {
            it.setName("PulseRing")
            it.components.set(TransformComponent(Vector3(0.03f, 0.066f, 0f), EulerAngles(0f, 0f, 0f), RING_REST))
            chest.addChild(it)
        }

        // Push target: the whole chest box (generous for ray input).
        makeTarget(chest, Vector3(0.40f, 0.13f, 0.30f))

        // Invisible quiz spots on the body (learn mode). Only "chest" is correct for CPR.
        fun spot(id: String, pos: Vector3, parent: Entity = root) {
            val e = ModelEntity(MeshResource.createSphere(0.045f), spotMat)
            e.setName("Spot_$id")
            e.components.set(TransformComponent(pos, EulerAngles(0f, 0f, 0f), Vector3(1f, 1f, 1f)))
            makeTarget(e, Vector3(0.09f, 0.09f, 0.09f))
            e.enabled = false
            parent.addChild(e)
            spots[id] = e
        }
        spot("upper_chest", Vector3(-0.15f, 0.07f, 0f))
        spot("chest", Vector3(0.02f, 0.075f, 0f))
        spot("belly", Vector3(0.30f, 0.06f, 0f))
        spot("left_ribs", Vector3(0.0f, 0.06f, 0.11f))
        return root
    }

    /** Pushes the chest down by [depthMeters] (0 = rest). */
    fun setCompression(depthMeters: Float) {
        if (!::chest.isInitialized) return // scene not built yet
        chest.components[TransformComponent::class.java]?.setPosition(Vector3(-0.02f, -depthMeters, 0f))
    }

    /** Beat pulse: 0 = rest, 1 = full pulse. */
    fun setPulse(amount: Float) {
        if (!::pulseRing.isInitialized) return // scene not built yet
        val s = 0.11f + 0.09f * amount
        pulseRing.components[TransformComponent::class.java]?.setScaleVector(Vector3(s, 0.01f, s))
    }

    fun showSpots(visible: Boolean) {
        spots.values.forEach { it.enabled = visible }
        handMarker.enabled = !visible
        pulseRing.enabled = !visible
    }

    fun owns(hit: Entity?, target: Entity): Boolean {
        var e = hit
        while (e != null) {
            if (e.id == target.id) return true
            e = e.getParent()
        }
        return false
    }

    fun destroy() {
        root.destroy(true)
    }

    private fun add(entity: Entity, pos: Vector3, name: String): Entity {
        entity.setName(name)
        entity.components.set(TransformComponent(pos, EulerAngles(0f, 0f, 0f), Vector3(1f, 1f, 1f)))
        root.addChild(entity)
        return entity
    }

    private fun makeTarget(entity: Entity, extents: Vector3) {
        entity.components.set(InteractableComponent())
        entity.components.set(
            CollisionComponent(
                collisionShape = listOf(ShapeResource.createBox(extents)),
                physicsMaterial = PhysicsMaterialResource(),
            ),
        )
    }

    private fun pbr(color: Color4, roughness: Float) =
        PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(color)
            setRoughness(roughness)
            setMetallic(0f)
        }.also { ownedMaterials += it }

    private fun unlit(color: Color4, mode: BlendingMode = BlendingMode.OPAQUE) =
        UnlitMaterial.create(mode).apply { setBaseColor(color) }.also { ownedMaterials += it }

    companion object {
        val SPOT_IDS = listOf("upper_chest", "chest", "belly", "left_ribs")
        private val RING_REST = Vector3(0.11f, 0.01f, 0.11f)
        /** Mannequin is modelled at ~1 m; shown at this scale inside the panel. */
        private const val ROOT_SCALE = 0.25f
    }
}
