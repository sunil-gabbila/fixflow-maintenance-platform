package com.fixflow.complaint.dto.request;

import com.fixflow.complaint.constant.ComplaintConstants;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateComplaintRequest {

    @NotBlank(message = "Title is required")
    @Size(min = ComplaintConstants.MIN_TITLE_LENGTH, max = ComplaintConstants.MAX_TITLE_LENGTH,
            message = "Title must be between 3 and 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = ComplaintConstants.MIN_DESCRIPTION_LENGTH, max = ComplaintConstants.MAX_DESCRIPTION_LENGTH,
            message = "Description must be between 10 and 5000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private ComplaintCategory category;

    private ComplaintPriority priority;

    @Size(max = ComplaintConstants.MAX_LOCATION_LENGTH, message = "Location must not exceed 255 characters")
    private String location;
}
