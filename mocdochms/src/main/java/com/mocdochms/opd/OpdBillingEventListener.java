package com.mocdochms.opd;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OpdBillingEventListener {

	private final OpdPublicApiService opdPublicApiService;

	public OpdBillingEventListener(OpdPublicApiService opdPublicApiService) {
		this.opdPublicApiService = opdPublicApiService;
	}

	@EventListener
	public void onOpdBillCreated(OpdBillCreatedEvent event) {
		opdPublicApiService.markBillCreated(event);
	}
}
