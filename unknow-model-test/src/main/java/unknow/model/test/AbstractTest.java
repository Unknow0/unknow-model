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

public class AbstractTest {
	final ModelLoader loader;

	protected AbstractTest(ModelLoader loader) {
		this.loader = loader;
	}

	static String type(Class<?> cl) {
		int i = 0;
		while (cl.isArray()) {
			cl = cl.getComponentType();
			i++;
		}
		if (i == 0)
			return cl.getName();
		StringBuilder sb = new StringBuilder(cl.getName());
		while (i-- > 0)
			sb.append("[]");
		return sb.toString();
	}

	static void assertMod(int mod, WithMod cl) {
		assertEquals(Modifier.isPublic(mod), cl.isPublic());
		assertEquals(Modifier.isProtected(mod), cl.isProtected());
		assertEquals(Modifier.isPrivate(mod), cl.isPrivate());
		assertEquals(Modifier.isAbstract(mod), cl.isAbstract());
		assertEquals(Modifier.isStatic(mod), cl.isStatic());
		assertEquals(Modifier.isAbstract(mod), cl.isAbstract());
		assertEquals(Modifier.isTransient(mod), cl.isTransient());
		// TODO add
//		assertEquals(Modifier.isFinal(mod), cl.isFinal());
		// not managed
//		Modifier.isInterface(mod)
//		Modifier.isNative(mod)
//		Modifier.isStrict(mod)
//		Modifier.isStrict(mod)
//		Modifier.isSynchronized(mod)
//		Modifier.isVolatile(mod)
	}

	static void assertClass(Class<?> clazz, TypeModel model) {
		assertTrue(model.isClass());
		assertClass(clazz, model.asClass());
	}

	static void assertClass(Class<?> clazz, ClassModel model) {
		assertMod(clazz.getModifiers(), model);
		assertEquals(clazz.getPackageName(), model.packageName());
		assertEquals(clazz.isInterface(), model.isInterface());
		assertEquals(type(clazz), model.name());
		if (clazz.isInterface())
			assertNull(model.superType());
		else
			assertEquals(type(clazz.getSuperclass()), model.superType().name());
		Class<?>[] interfaces = clazz.getInterfaces();
		assertEquals(interfaces.length, model.interfaces().size());
		for (Class<?> i : interfaces)
			assertInterface(i, model);

		// TODO add link to outer class

		assertAnnotation(clazz.getDeclaredAnnotations(), model);

		Field[] fields = clazz.getDeclaredFields();
		assertEquals(fields.length, model.fields().size());
		for (Field f : fields)
			assertField(f, model);

		Method[] methods = clazz.getDeclaredMethods();
		assertEquals(methods.length, model.methods().size());
		for (Method m : methods)
			assertMethod(m, model);

		Constructor<?>[] constructors = clazz.getDeclaredConstructors();
		assertEquals(constructors.length, model.constructors().size());
		for (Constructor<?> c : constructors)
			assertContructor(c, model);
	}

	static void assertInterface(Class<?> i, ClassModel model) {
		assertTrue(model.interfaces().stream().filter(c -> c.name().equals(i.getName())).findAny().isPresent());
	}

	static void assertField(Field f, ClassModel model) {
		FieldModel field = model.field(f.getName()).orElse(null);
		assertNotNull(field, "Missing field " + f);
		assertMod(f.getModifiers(), field);
		assertEquals(f.getName(), field.name());
		assertEquals(f.getType().getTypeName(), field.type().name());
		Annotation[] a = f.getDeclaredAnnotations();
		assertEquals(a.length, field.annotations().size());
	}

	private static void assertMethod(Method m, ClassModel model) {
		Parameter[] params = m.getParameters();
		TypeModel[] t = new TypeModel[params.length];
		for (int i = 0; i < params.length; i++)
			t[i] = new DummyClass(type(params[i].getType()));

		MethodModel o = model.method(m.getName(), t).orElse(null);
		assertNotNull(o, "missing " + m.getName());
		assertEquals(model, o.parent());
		assertMod(m.getModifiers(), o);
		assertEquals(type(m.getReturnType()), o.type().name());
		assertEquals(params.length, o.parameters().size());
		for (int i = 0; i < params.length; i++) {
			Parameter p = params[i];
			ParamModel mp = o.parameter(i);
			assertEquals(o, mp.parent());
			assertEquals(i, mp.index());
			assertAnnotation(p.getAnnotations(), mp);
			assertEquals(type(p.getType()), mp.type().name());
		}
	}

	private static void assertContructor(Constructor<?> c, ClassModel model) {
		Parameter[] params = c.getParameters();
		TypeModel[] t = new TypeModel[params.length];
		for (int i = 0; i < params.length; i++)
			t[i] = new DummyClass(type(params[i].getType()));

		MethodModel o = model.constructor(t).orElse(null);
		assertNotNull(o, "missing constructor " + c);
		assertEquals(model, o.parent());
		assertMod(c.getModifiers(), o);
		assertEquals(params.length, o.parameters().size());
		for (int i = 0; i < params.length; i++) {
			Parameter p = params[i];
			ParamModel mp = o.parameter(i);
			assertEquals(o, mp.parent());
			assertEquals(i, mp.index());
			assertAnnotation(p.getAnnotations(), mp);
			assertEquals(type(p.getType()), mp.type().name());
		}
	}

	static void assertAnnotation(Annotation[] annotations, WithAnnotation model) {
		assertEquals(annotations.length, model.annotations().size());
		for (Annotation a : annotations) {
			Class<? extends Annotation> type = a.annotationType();
			AnnotationModel o = model.annotation(type).orElse(null);
			assertAnnotationValue(a, o, "");
		}
	}

	static void assertAnnotationValue(Annotation expected, AnnotationModel actual, String path) {
		assertNotNull(actual, "Missing annotation " + path);
		Class<? extends Annotation> type = expected.annotationType();
		Method[] methods = type.getDeclaredMethods();
		assertEquals(methods.length, actual.members().size());
		for (int i = 0; i < methods.length; i++) {
			Method m = methods[i];
			AnnotationMemberModel am = actual.member(m.getName()).orElse(null);
			assertNotNull(am, "Missing annotation member " + path + ">" + type.getName() + "." + m.getName());
			try {
				assertAnnotationValue(m.invoke(expected), am, path + ">" + type.getName() + "." + m.getName());
			} catch (Exception e) {
				fail(e);
			}
		}
	}

	static void assertAnnotationValue(Object expected, AnnotationValue actual, String path) {
		assertNotNull(actual, "Missing value for " + path);

		if (expected instanceof Annotation)
			assertAnnotationValue((Annotation) expected, actual.asAnnotation(), path);
		else if (expected instanceof Class<?>)
			assertEquals(type((Class<?>) expected), actual.asClass().name(), path);
		else if (expected instanceof Enum<?>)
			assertEquals(((Enum<?>) expected).name(), actual.asLiteral(), path);
		else if (expected == null)
			assertEquals(null, actual.asLiteral());
		else if (expected.getClass().isArray()) {
			int length = Array.getLength(expected);
			AnnotationValue[] values = actual.asArray();

			assertNotNull(values, "Expected an array for " + path);
			assertEquals(length, values.length, "Array length for " + path);

			for (int i = 0; i < length; i++) {
				assertAnnotationValue(Array.get(expected, i), values[i], path + "[" + i + "]");
			}
		} else
			assertEquals(expected.toString(), actual.asLiteral(), path);
	}

}
