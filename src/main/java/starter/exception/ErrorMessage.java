package starter.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorMessage {
    private MessageType messageType;

    //Extra information
    private String ofStatic;

    public String prepareErrorMessage() {
        StringBuilder builder = new StringBuilder();

        if (messageType != null) {
            builder.append(messageType.getMessage());
        }

        if(ofStatic!=null) {
            builder.append(" : ").append(ofStatic);
        }
        return builder.toString();
    }
}
