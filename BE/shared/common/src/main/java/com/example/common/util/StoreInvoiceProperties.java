package com.example.common.util;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// Thong tin cua hang/ngan hang in tren hoa don PDF (diary) - truoc day hardcode thang trong
// ExportDiaryDetailToPDFService (dia chi, SDT, MST, so tai khoan gia lap), doi dia chi/MST/STK
// that phai sua code + build lai. Gio chuyen qua properties, sua qua bien moi truong.
@ConfigurationProperties(prefix = "app.invoice")
@Component
@Getter
@Setter
public class StoreInvoiceProperties {

    private String storeName;

    private String storeAddress;

    private String storePhone;

    private String storeTaxCode;

    private String bankAccount;

    private String bankName;

}
