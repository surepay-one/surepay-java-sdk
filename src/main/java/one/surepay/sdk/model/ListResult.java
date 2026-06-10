package one.surepay.sdk.model;

import java.util.List;

public record ListResult<T>(
    List<T> items,
    int total,
    int page,
    int pageSize,
    int totalPages
) {}
