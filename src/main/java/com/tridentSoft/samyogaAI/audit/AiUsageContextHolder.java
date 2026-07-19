package com.tridentSoft.samyogaAI.audit;

public final class AiUsageContextHolder {

	private static final ThreadLocal<AiUsageContext> CONTEXT = new ThreadLocal<>();

	private AiUsageContextHolder() {
	}

	public static void set(String customerId, String taskName) {
		CONTEXT.set(new AiUsageContext(customerId, taskName));
	}

	public static AiUsageContext get() {
		return CONTEXT.get();
	}

	public static void clear() {
		CONTEXT.remove();
	}

}
