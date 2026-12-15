package at.spengergasse.workout.persistence.converters;

import at.spengergasse.workout.domain.models.Email;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// JPA: gilt für jedes Feld vom Typ Email, ohne Annotation am Feld
@Converter(autoApply = true)
public class EmailConverter implements AttributeConverter<Email, String> {

    @Override
    public String convertToDatabaseColumn(Email email) {
        return email != null ? email.value() : null; // Entity -> DB
    }

    @Override
    public Email convertToEntityAttribute(String dbData) {
        return dbData != null ? new Email(dbData) : null; // DB -> Entity
    }
}
