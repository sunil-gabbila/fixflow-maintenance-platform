package com.fixflow.complaint.dto.request;

import com.fixflow.complaint.constant.ComplaintConstants;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateComplaintRequest {

    @Size(min = ComplaintConstants.MIN_TITLE_LENGTH, max = ComplaintConstants.MAX_TITLE_LENGTH,
            message = "Title must be between 3 and 255 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Title must contain non-whitespace characters")
    private String title;

    @Size(min = ComplaintConstants.MIN_DESCRIPTION_LENGTH, max = ComplaintConstants.MAX_DESCRIPTION_LENGTH,
            message = "Description must be between 10 and 5000 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Description must contain non-whitespace characters")
    private String description;

    private ComplaintCategory category;

    private ComplaintPriority priority;

    @Size(max = ComplaintConstants.MAX_LOCATION_LENGTH, message = "Location must not exceed 255 characters")
    private String location;
}
