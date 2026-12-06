package unknow.model.test;

public enum TestEnum {
	A;

	@TestAnn("42")
	@TestAnn(value = "value", enumValue = A)
	enum Inner {
		INNERA(0), innerB(1);

		final int v;

		private Inner(int v) {
			this.v = v;
		}

		int v() {
			return v;
		}

		static Inner fromV(int v) {
			for (Inner i : values()) {
				if (i.v == v)
					return i;
			}
			return null;
		}
	}
}
