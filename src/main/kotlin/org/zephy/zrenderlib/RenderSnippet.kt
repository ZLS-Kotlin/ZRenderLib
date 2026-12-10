package org.zephy.zrenderlib

//#if MC<26.3
//$$import com.mojang.blaze3d.pipeline.RenderPipeline
//$$import net.minecraft.client.renderer.RenderPipelines
//#elseif MC<26.4
//$$import com.mojang.renderpearl.api.pipeline.RenderPipeline
//$$import net.minecraft.client.renderer.RenderPipelines
//#else
import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
//#endif

enum class RenderSnippet(val mcValue: RenderPipeline.Snippet) {
    //#if MC<26.4
    //$$TERRAIN_SNIPPET(RenderPipelines.TERRAIN_SNIPPET),
    //$$ENTITY_SNIPPET(RenderPipelines.ENTITY_SNIPPET),
    //$$BEACON_BEAM_SNIPPET(RenderPipelines.BEACON_BEAM_SNIPPET),
    //$$TEXT_SNIPPET(RenderPipelines.TEXT_SNIPPET),
    //$$END_PORTAL_SNIPPET(RenderPipelines.END_PORTAL_SNIPPET),
    //$$CLOUDS_SNIPPET(RenderPipelines.CLOUDS_SNIPPET),
    //$$LINES_SNIPPET(RenderPipelines.LINES_SNIPPET),
    //$$POSITION_COLOR_SNIPPET(RenderPipelines.DEBUG_FILLED_SNIPPET),
    //$$PARTICLE_SNIPPET(RenderPipelines.PARTICLE_SNIPPET),
    //$$WEATHER_SNIPPET(RenderPipelines.WEATHER_SNIPPET),
    //$$GUI_SNIPPET(RenderPipelines.GUI_SNIPPET),
    //$$POSITION_TEX_COLOR_SNIPPET(RenderPipelines.GUI_TEXTURED_SNIPPET),
    //$$OUTLINE_SNIPPET(RenderPipelines.OUTLINE_SNIPPET),
    //$$POST_EFFECT_PROCESSOR_SNIPPET(RenderPipelines.POST_PROCESSING_SNIPPET),
    //#else
    TERRAIN_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/terrain")
            .withFragmentShader("core/terrain")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .buildSnippet()
    ),
    ENTITY_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2)
            .buildSnippet()
    ),
    BEACON_BEAM_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/rendertype_beacon_beam")
            .withFragmentShader("core/rendertype_beacon_beam")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .buildSnippet()
    ),
    TEXT_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/text")
            .withFragmentShader("core/text")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .buildSnippet()
    ),
    END_PORTAL_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/rendertype_end_portal")
            .withFragmentShader("core/rendertype_end_portal")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
            .buildSnippet()
    ),
    CLOUDS_SNIPPET(
        RenderPipeline.builder(RenderPipelines.CLOUDS_IN_FOG_SNIPPET)
            .withVertexShader("core/clouds")
            .withFragmentShader("core/clouds")
            .buildSnippet()
    ),
    LINES_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .buildSnippet()
    ),
    POSITION_COLOR_SNIPPET(
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .buildSnippet()
    ),
    PARTICLE_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/particle")
            .withFragmentShader("core/particle")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .buildSnippet()
    ),
    WEATHER_SNIPPET(
        RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/particle")
            .withFragmentShader("core/particle")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .buildSnippet()
    ),
    GUI_SNIPPET(
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/gui")
            .withFragmentShader("core/gui")
            .buildSnippet()
    ),
    POSITION_TEX_COLOR_SNIPPET(
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .buildSnippet()
    ),
    OUTLINE_SNIPPET(RenderPipelines.OUTLINE_SNIPPET),
    POST_EFFECT_PROCESSOR_SNIPPET(
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withVertexShader("core/screentriangle")
            .withFragmentShader("core/blit_screen")
            .buildSnippet()
    ),
    //#endif
    ;

    fun toMC() = mcValue

    companion object {
        @JvmStatic
        fun fromMC(mcValue: RenderPipeline.Snippet) = RenderSnippet.entries.first { it.mcValue == mcValue }
    }
}
