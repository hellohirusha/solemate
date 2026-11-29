package com.hirusha.solemate.listener;

public interface OnAdminActionListener {
    void onApprove(String id, String type);

    void onReject(String id, String type, String reason);

    void onRemove(String id, String type);

    void onViewDetails(String id, String type);
}
