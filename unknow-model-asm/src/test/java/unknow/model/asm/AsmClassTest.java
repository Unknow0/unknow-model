package unknow.model.asm;

import unknow.model.test.AbstractClassTest;

public class AsmClassTest extends AbstractClassTest {

	public AsmClassTest() {
		super(new AsmModelLoader(AsmClassTest.class.getClassLoader()));
	}
}
