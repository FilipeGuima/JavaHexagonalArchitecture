package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kdg.be.prog6.restaurant.domain.FoodTag;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Converter
public class FoodTagListConverter implements AttributeConverter<List<FoodTag>, String> {

    private static final String SEPARATOR = ",";

    @Override
    public String convertToDatabaseColumn(List<FoodTag> attribute) {
        if (attribute == null || attribute.isEmpty()) return null;
        return attribute.stream().map(Enum::name).collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public List<FoodTag> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) return Collections.emptyList();
        return Arrays.stream(dbData.split(SEPARATOR))
                .map(String::trim)
                .map(FoodTag::valueOf)
                .collect(Collectors.toList());
    }
}
