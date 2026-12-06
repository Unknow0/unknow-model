package unknow.model.asm;

import unknow.model.test.AbstractEnumTest;

public class AsmEnumTest extends AbstractEnumTest {

	public AsmEnumTest() {
		super(new AsmModelLoader(AsmClassTest.class.getClassLoader()));
	}

}
