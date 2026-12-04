package dev.rylex.questaddons.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.ftb.mods.ftbquests.util.component.ContentTypes;
import dev.rylex.questaddons.compat.jei.JeiCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.text.translate.UnicodeUnescaper;

public final class DescriptionJsonFixer {
    private static final UnicodeUnescaper UNESCAPER = new UnicodeUnescaper();

    private DescriptionJsonFixer() {}

    /** Line numbers in {@code unfixable} are 1-based. */
    public record Result(String text, int fixed, List<Integer> unfixable) {}

    public static Result fix(String text, HolderLookup.Provider provider) {
        String[] lines = text.split("\n", -1);
        int fixed = 0;
        List<Integer> unfixable = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (ComponentJsonRepair.isCustomLine(line)) {
                Optional<JsonElement> repaired = LenientJson.parse(line).filter(json -> parsesCustom(json, provider));
                if (repaired.isEmpty()) {
                    unfixable.add(i + 1);
                } else if (strict(line).filter(repaired.get()::equals).isEmpty()) {
                    lines[i] = repaired.get().toString();
                    fixed++;
                }
                continue;
            }
            if (!ComponentJsonRepair.looksLikeComponent(line)) {
                continue;
            }
            Optional<JsonElement> repaired = LenientJson.parse(line)
                    .map(json -> ComponentJsonRepair.repairLine(json, DescriptionJsonFixer::name))
                    .filter(json -> LegacyLinks.migrate(json, DescriptionJsonFixer::recipeOutput))
                    .filter(json -> parses(json, provider));
            if (repaired.isEmpty()) {
                unfixable.add(i + 1);
            } else {
                String spaced = spaced(line, repaired.get(), provider);
                if (!spaced.equals(line)) {
                    lines[i] = spaced;
                    fixed++;
                }
            }
        }
        return new Result(String.join("\n", lines), fixed, List.copyOf(unfixable));
    }

    private static String spaced(String line, JsonElement repaired, HolderLookup.Provider provider) {
        if (alreadyWorks(line, repaired, provider)) {
            String respaced = JsonSpacing.spaced(line);
            if (strict(respaced).filter(repaired::equals).isPresent()) {
                return respaced;
            }
        }
        return JsonSpacing.spaced(repaired.toString());
    }

    private static Optional<JsonElement> strict(String line) {
        try {
            return Optional.of(JsonParser.parseString(UNESCAPER.translate(line)));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private static boolean alreadyWorks(String line, JsonElement repaired, HolderLookup.Provider provider) {
        boolean bracketed =
                (line.startsWith("[") && line.endsWith("]")) || (line.startsWith("{") && line.endsWith("}"));
        return bracketed
                && strict(line)
                        .filter(current -> current.equals(repaired) && parses(current, provider))
                        .isPresent();
    }

    private static Optional<String> name(String key) {
        Language language = Language.getInstance();
        return language.has(key) ? Optional.of(language.getOrDefault(key)) : Optional.empty();
    }

    private static Optional<LegacyLinks.Output> recipeOutput(String category, String recipeId) {
        return JeiCompat.isLoaded() ? JeiCompat.recipeOutput(category, recipeId) : Optional.empty();
    }

    private static boolean parsesCustom(JsonElement json, HolderLookup.Provider provider) {
        return ContentTypes.CODEC
                .parse(provider.createSerializationContext(JsonOps.INSTANCE), json)
                .isSuccess();
    }

    private static boolean parses(JsonElement json, HolderLookup.Provider provider) {
        try {
            return Component.Serializer.fromJson(json, provider) != null;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
