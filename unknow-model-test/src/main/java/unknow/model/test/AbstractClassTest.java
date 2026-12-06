package unknow.model.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import unknow.model.api.AnnotationMemberModel;
import unknow.model.api.AnnotationModel;
import unknow.model.api.AnnotationValue;
import unknow.model.api.ClassModel;
import unknow.model.api.FieldModel;
import unknow.model.api.MethodModel;
import unknow.model.api.ModelLoader;
import unknow.model.api.ParamModel;
import unknow.model.api.TypeModel;
import unknow.model.api.WithAnnotation;
import unknow.model.api.WithMod;
import unknow.model.test.TestEmptyClass.EmptyInter;

@SuppressWarnings("unused")
public abstract class AbstractClassTest extends AbstractTest {

	protected AbstractClassTest(ModelLoader loader) {
		super(loader);
	}

	@Test
	void empty() throws NoSuchMethodException, SecurityException {
		assertClass(TestEmptyClass.class, loader.get(TestEmptyClass.class.getName()));
	}

	@Test
	void emptyInterface() {
		assertClass(EmptyInter.class, loader.get(EmptyInter.class.getName()));
	}

	@Marker
	@TestAnn("test")
	private static abstract class Simple extends TestEmptyClass implements EmptyInter {
		int field1;
		private List<String> list;

		Simple(int field1) {
			this.field1 = field1;
		}

		public <T> T doStuff() {
			return null;
		}

		static void compute(String s) { //
		}
	}

	@Test
	void simple() {
		assertClass(Simple.class, loader.get(Simple.class.getName()));
	}

	private static abstract class Generic<T extends Number> extends ArrayList<T> implements List<T> {
		private static final long serialVersionUID = 1L;

		public T doStuff() {
			return null;
		}

		static List<String> compute(List<String> s) {
			return s;
		}

		private class Inner { // ok
		}
	}

	@Test
	void generic() {
		TypeModel t = loader.get(Generic.class.getName());
		assertTrue(t.isClass());
		ClassModel cl = t.asClass();
		assertClass(Generic.class, cl);
		assertEquals(Generic.class.getName() + "<T extends java.lang.Number>", cl.genericName());
	}

	@Test
	void genericInner() {
		TypeModel t = loader.get(Generic.Inner.class.getName());
		assertTrue(t.isClass());
		assertClass(Generic.Inner.class, t.asClass());
	}
}
