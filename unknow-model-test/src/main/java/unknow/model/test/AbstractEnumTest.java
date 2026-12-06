package unknow.model.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import unknow.model.api.EnumModel;
import unknow.model.api.ModelLoader;
import unknow.model.api.TypeModel;

public abstract class AbstractEnumTest extends AbstractTest {

	protected AbstractEnumTest(ModelLoader loader) {
		super(loader);
	}

	static enum Empty { // ok
	}

	static void assertEnum(Class<?> cl, TypeModel type) {
		assertTrue(type.isEnum());
		assertEnum(cl, type.asEnum());
		assertClass(cl, type);
	}

	static void assertEnum(Class<?> cl, EnumModel type) {
		assertEquals(cl.getName(), type.name());
		assertAnnotation(cl.getDeclaredAnnotations(), type);

		Object[] constants = cl.getEnumConstants();
		assertEquals(constants.length, type.entries().size());
		for (int i = 0; i < constants.length; i++) {
			Enum<?> constant = (Enum<?>) constants[i];

			EnumModel.EnumConstant modelConstant = type.entry(constant.name()).orElse(null);
			assertNotNull(modelConstant, "Missing enum constant " + constant.name());
			assertEquals(constant.name(), type.entries().get(i).name(), "Enum constant order");

			// Les constantes enum sont représentées par des champs dans le bytecode.
			try {
				Field field = cl.getDeclaredField(constant.name());
				assertAnnotation(field.getDeclaredAnnotations(), modelConstant);
			} catch (Exception e) {
				fail(e);
			}
		}
	}

	@Test
	void empty() {
		assertEnum(Empty.class, loader.get(Empty.class.getName()));
	}

	@Test
	void test() {
		assertEnum(TestEnum.class, loader.get(TestEnum.class.getName()));
	}

	@Test
	void inner() {
		assertEnum(TestEnum.Inner.class, loader.get(TestEnum.Inner.class.getName()));
	}
}
