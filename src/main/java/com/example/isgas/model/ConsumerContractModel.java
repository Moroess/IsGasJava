package com.example.isgas.model;

import java.time.LocalDate;

public class ConsumerContractModel {
    private int contractId;
    private int consumerId;
    private String contractNum;
    private String typeName;
    private LocalDate signupDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private int isSend;
    private int isSigned;

    public ConsumerContractModel(int contractId, int consumerId, String contractNum, String typeName,
                                 LocalDate signupDate, LocalDate startDate, LocalDate endDate,
                                 int isSend, int isSigned) {
        this.contractId = contractId;
        this.consumerId = consumerId;
        this.contractNum = contractNum;
        this.typeName = typeName;
        this.signupDate = signupDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isSend = isSend;
        this.isSigned = isSigned;
    }

    public int getContractId() { return contractId; }
    public int getConsumerId() { return consumerId; }
    public String getContractNum() { return contractNum; }
    public String getTypeName() { return typeName; }
    public LocalDate getSignupDate() { return signupDate; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getIsSend() { return isSend == 1 ? "Да" : "Нет"; }
    public String getIsSigned() { return isSigned == 1 ? "Да" : "Нет"; }
    public int getIsSendRaw() { return isSend; }
    public int getIsSignedRaw() { return isSigned; }
}