package com.kyc.payments.constants;

public final class AppConstants {

    public static final String NAME_SPACE_PAYMENTS_URI = "http://kyc-payments.com/PaymentTypes";
    public static final String NAME_SPACE_HEADER_URI = "http://kyc-payments.com/HeaderTypes";

    public static final String ERROR_CODE_001 = "001";
    public static final String ERROR_CODE_002 = "002";
    public static final String ERROR_CODE_003 = "003";
    public static final String ERROR_CODE_004 = "004";
    public static final String ERROR_CODE_005 = "005";
    public static final String ERROR_CODE_006 = "006";
    public static final String ERROR_CODE_007 = "007";
    public static final String ERROR_CODE_008 = "008";
    public static final String ERROR_CODE_009 = "009";
    public static final String ERROR_CODE_010 = "010";
    public static final String ERROR_CODE_011 = "011";

    public static final String KYC_CARD_PAYMENT_REQ_CHANNEL = "kycCardPaymentReqChannel";
    public static final String KYC_FILE_PAYMENT_ERROR_CHANNEL = "kycFilePaymentErrorChannel";

    public static final int FILE_PAYMENT_REFERENCE_INDEX = 0;
    public static final int FILE_PAYMENT_AMOUNT_INDEX = 1;
    public static final int FILE_PAYMENT_CONCEPT_INDEX = 2;
    public static final int FILE_PAYMENT_DATE_INDEX = 3;

    public static final String SUCCESS = "SUCCESS";

    public static final String MESSAGE_HEADER_FILE_TOTAL_RECORDS = "message_header_file_total_records";
    public static final String MESSAGE_HEADER_FILE_PROCESSED_RECORDS = "message_header_file_processed_records";
    public static final String MESSAGE_HEADER_RECORD_STATUS = "message_header_record_status";
    public static final String MESSAGE_HEADER_FILE_STATUS = "message_header_file_status";
    public static final String MESSAGE_HEADER_FILE_DETAIL_STATUS = "message_header_file_detail_status";

    public static final String FILE_REFERENCE_APP = "FILE_REFERENCE_APP";
    public static final String FILE_REFERENCE_ID_BILL = "FILE_REFERENCE_ID_BILL";
    public static final String FILE_REFERENCE_DATE =  "FILE_REFERENCE_DATE";
    public static final String FILE_REFERENCE_VERIFIED_DIGITS = "FILE_REFERENCE_VERIFIED_DIGITS";

    public static final int FILE_REFERENCE_APP_INDEX_LIMIT = 3;
    public static final int FILE_REFERENCE_ID_BILL_INDEX_LIMIT = 13;
    public static final int FILE_REFERENCE_DATE_INDEX_LIMIT = 19;
    public static final int FILE_REFERENCE_VERIFIED_DIGITS_INDEX_LIMIT = 21;

    private AppConstants(){}
}
