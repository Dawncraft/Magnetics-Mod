package io.github.dawncraft.magnetics.registry

import io.github.dawncraft.magnetics.MagneticsMod
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import java.util.function.Supplier

class RegistryEntry<R : Any, T : R>(
    val registryKey: ResourceKey<out Registry<R>>,
    val name: String,
    val id: Identifier,
    val key: ResourceKey<R>,
    private val factory: () -> T,
) : Supplier<T> {
    private var boundValue: T? = null

    override fun get(): T =
        boundValue ?: error("Registry entry '$id' ($registryKey) accessed before registration")

    fun isBound(): Boolean = boundValue != null

    fun createAndBind(): T {
        val created = factory()
        boundValue = created
        return created
    }
}

class RegistryGroup<R : Any>(
    val registryKey: ResourceKey<out Registry<R>>,
) {
    private val registeredEntries = mutableListOf<RegistryEntry<R, out R>>()
    val entries: List<RegistryEntry<R, out R>> get() = registeredEntries

    fun <T : R> register(name: String, factory: (ResourceKey<R>) -> T): RegistryEntry<R, T> {
        val id = MagneticsMod.id(name)
        val key = ResourceKey.create(registryKey, id)
        val entry = RegistryEntry(registryKey, name, id, key) { factory(key) }
        registeredEntries += entry
        return entry
    }

    fun holder(registry: Registry<R>, entry: RegistryEntry<R, out R>): Holder<R> {
        val found = registry.get(entry.key)
        return if (found.isPresent) found.get() else registry.wrapAsHolder(entry.get())
    }
}
