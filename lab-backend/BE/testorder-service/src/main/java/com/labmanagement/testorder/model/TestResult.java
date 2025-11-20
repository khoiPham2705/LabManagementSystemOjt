package com.labmanagement.testorder.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Document(collection = "testresults")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestResult {

    @Id
    @Hidden
    private String id;
    

    
    @Indexed
    private String resultCode; 

    @Indexed
    private String orderCode;
    
    private String testType; 
    private String value; 
    private String referenceRange; 
    private String interpretation; 
    private String instrumentId;
    private String instrumentUsed;

    @Schema(description = "Unit of measure", example = "mmol/L")
    private String unitOfMeasure;

    @Schema(description = "Automated flag based on flagging rules (N=Normal, H=High, L=Low, C=Critical)", example = "H")
    private String flag;
    

    
    @Schema(description = "List of reagents and quantities consumed for this specific result")
    private List<ReagentUsage> reagentsUsed = new ArrayList<>();
    
   
    private String rawPayload; 
    private Date processedAt;

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public void setProcessedAt(Date processedAt) {
        this.processedAt = processedAt;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public Date getProcessedAt() {
        return processedAt;
    }
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdBy = "anonymous";

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @CreatedDate 
    private Date createdAt = new Date(); 

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String updatedBy;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @LastModifiedDate 
    private Date updatedAt = new Date(); 
    
  
    @Hidden
    private List<UpdateHistory> updateHistory = new ArrayList<>(); 
    
  
    @JsonProperty(value = "isDeleted", access = JsonProperty.Access.READ_ONLY)
    private boolean isDeleted = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date deletedAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String deletedBy;

    @Data
    @NoArgsConstructor
    @Hidden
    public static class ReagentUsage {
        @Schema(description = "Id thuốc thử", example = "9999999999999999")
        private String reagentId; 

        @Schema(description = "Tên thuốc thử tại thời điểm chạy máy", example = "Glucose Reagent")
        private String reagentName;

        @Schema(description = "Số LOT của thuốc thử", example = "LOT-456A")
        private String reagentLot; 

        @Schema(description = "Số lượng đã sử dụng", example = "1.5")
        private Double quantityUsed;

        @Schema(description = "Đơn vị đo lường", example = "ml")
        private String unitOfMeasure; 
    }
 
    @Hidden
    public static class UpdateHistory {
        private String updatedBy;
        private Date updatedAt = new Date();
        private List<String> changedFields = new ArrayList<>();

        public String getUpdatedBy() { return updatedBy; }
        public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
        public Date getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
        public List<String> getChangedFields() { return changedFields; }
        public void setChangedFields(List<String> changedFields) { this.changedFields = changedFields; }
    }



    
    public void setId(String id) {
        this.id = id;
    }

    public String getId() { return id; }

    public String getResultCode() { return resultCode; }
    public void setResultCode(String resultCode) { this.resultCode = resultCode; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }

    public String getInterpretation() { return interpretation; }
    public void setInterpretation(String interpretation) { this.interpretation = interpretation; }

    public String getInstrumentUsed() { return instrumentUsed; }
    public void setInstrumentUsed(String instrumentUsed) { this.instrumentUsed = instrumentUsed; }


    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public List<UpdateHistory> getUpdateHistory() { return updateHistory; }
    public void setUpdateHistory(List<UpdateHistory> updateHistory) { this.updateHistory = updateHistory; }

    public boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }

    public Date getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Date deletedAt) { this.deletedAt = deletedAt; }

    public String getDeletedBy() { return deletedBy; }
    public void setDeletedBy(String deletedBy) { this.deletedBy = deletedBy; }

    public List<ReagentUsage> getReagentsUsed() {
        return reagentsUsed;
    }

    public void setReagentsUsed(List<ReagentUsage> reagentsUsed) {
        this.reagentsUsed = reagentsUsed;
    }

    public String getFlag() {
        return flag;
    }
    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public String getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(String instrumentId) {
        this.instrumentId = instrumentId;
    }

    
    
}