package one.surepay.sdk.payouts;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringJoiner;

public final class ListPayoutsParams {
    private Integer page;
    private Integer pageSize;
    private String status;
    private String search;
    private String fromDate;
    private String toDate;

    public static ListPayoutsParams create() { return new ListPayoutsParams(); }

    public ListPayoutsParams page(int v)         { this.page = v;     return this; }
    public ListPayoutsParams pageSize(int v)     { this.pageSize = v; return this; }
    public ListPayoutsParams status(String v)    { this.status = v;   return this; }
    public ListPayoutsParams search(String v)    { this.search = v;   return this; }
    public ListPayoutsParams fromDate(String v)  { this.fromDate = v; return this; }
    public ListPayoutsParams toDate(String v)    { this.toDate = v;   return this; }

    String toQueryString() {
        StringJoiner j = new StringJoiner("&");
        if (page != null) j.add("page=" + page);
        if (pageSize != null) j.add("page_size=" + pageSize);
        if (status != null && !status.isEmpty()) j.add("status=" + status);
        if (search != null && !search.isEmpty()) j.add("search=" + URLEncoder.encode(search, StandardCharsets.UTF_8));
        if (fromDate != null && !fromDate.isEmpty()) j.add("from_date=" + fromDate);
        if (toDate != null && !toDate.isEmpty()) j.add("to_date=" + toDate);
        String qs = j.toString();
        return qs.isEmpty() ? "" : "?" + qs;
    }
}
