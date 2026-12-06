plugins {
    alias(ft.plugins.dependency) apply false
}

stonecutter active "1.21.1"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    swaps["mod_version"] = "\"${properties["mod.version"]}\";"
    swaps["minecraft"] = "\"${current.version}\";"

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.parsed >= "26.1") {
            replace("classTweaker v2 named", "classTweaker v2 official")
            replace("playS2C()", "clientboundPlay()")
            replace("playC2S()", "serverboundPlay()")
        }

        string(current.parsed >= "26.2") {
            replace("import com.mikarific.eidtracker.mixins.accessors.EntityAccessor;", "import com.mikarific.eidtracker.mixins.accessors.ServerLevelAccessor;")
            replace("EntityAccessor.eidtracker\$getEntityCounter()", "ServerLevelAccessor.eidtracker\$getEntityCounter()")
        }
    }
}
