package com.etherium.roaster_management.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.util.List;


@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String state;
    private Boolean status;
    private String invoicingCompany;
    private String defaultInvoiceSubject;
    private String invoiceAttentionTo;
    private String billingCycle;
    private String paymentTerms;
    private String invoiceTemplate;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Site> sites;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public String getInvoicingCompany() {
        return invoicingCompany;
    }

    public void setInvoicingCompany(String invoicingCompany) {
        this.invoicingCompany = invoicingCompany;
    }

    public String getDefaultInvoiceSubject() {
        return defaultInvoiceSubject;
    }

    public void setDefaultInvoiceSubject(String defaultInvoiceSubject) {
        this.defaultInvoiceSubject = defaultInvoiceSubject;
    }

    public String getInvoiceAttentionTo() {
        return invoiceAttentionTo;
    }

    public void setInvoiceAttentionTo(String invoiceAttentionTo) {
        this.invoiceAttentionTo = invoiceAttentionTo;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(String billingCycle) {
        this.billingCycle = billingCycle;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getInvoiceTemplate() {
        return invoiceTemplate;
    }

    public void setInvoiceTemplate(String invoiceTemplate) {
        this.invoiceTemplate = invoiceTemplate;
    }

    public List<Site> getSites() {
        return sites;
    }

    public void setSites(List<Site> sites) {
        this.sites = sites;
    }
}
