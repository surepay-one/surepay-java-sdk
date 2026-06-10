package one.surepay.sdk.deposits;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringJoiner;

public final class ListDepositsParams {
    private Integer page;
    private Integer pageSize;
    private String status;
    private String search;
    private String fromDate;
    private String toDate;

    public static ListDepositsParams create() { return new ListDepositsParams(); }

    public ListDepositsParams page(int v)         { this.page = v;      return this; }
    public ListDepositsParams pageSize(int v)     { this.pageSize = v;  return this; }
    public ListDepositsParams status(String v)    { this.status = v;    return this; }
    public ListDepositsParams search(String v)    { this.search = v;    return this; }
    public ListDepositsParams fromDate(String v)  { this.fromDate = v;  return this; }
    public ListDepositsParams toDate(String v)    { this.toDate = v;    return this; }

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
