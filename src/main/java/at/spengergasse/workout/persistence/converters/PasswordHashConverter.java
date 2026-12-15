package at.spengergasse.workout.persistence.converters;

import at.spengergasse.workout.domain.models.PasswordHash;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// JPA: gilt für jedes Feld vom Typ PasswordHash, ohne Annotation am Feld
@Converter(autoApply = true)
public class PasswordHashConverter implements AttributeConverter<PasswordHash, String> {

    @Override
    public String convertToDatabaseColumn(PasswordHash passwordHash) {
        return passwordHash != null ? passwordHash.value() : null; // Entity -> DB
    }

    @Override
    public PasswordHash convertToEntityAttribute(String dbData) {
        return dbData != null ? new PasswordHash(dbData) : null; // DB -> Entity
    }
}
