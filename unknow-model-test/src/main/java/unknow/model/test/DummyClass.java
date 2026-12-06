package unknow.model.test;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import unknow.model.api.AnnotationModel;
import unknow.model.api.ClassModel;
import unknow.model.api.FieldModel;
import unknow.model.api.MethodModel;
import unknow.model.api.TypeParamModel;

public class DummyClass implements ClassModel {
	public static final DummyClass OBJECT = new DummyClass("java.lang.Object");
	public static final DummyClass STRING = new DummyClass("java.lang.String");
	public static final DummyClass LIST = new DummyClass("java.util.List");

	private final String name;

	public DummyClass(String name) {
		this.name = name;
	}

	@Override
	public String name() {
		return name;
	}
	
	@Override
	public String toString() {
		return name;
	}

	@Override
	public Collection<AnnotationModel> annotations() {
		return Collections.emptyList();
	}

	@Override
	public boolean isTransient() {
		return false;
	}

	@Override
	public boolean isStatic() {
		return false;
	}

	@Override
	public boolean isPublic() {
		return true;
	}

	@Override
	public boolean isProtected() {
		return false;
	}

	@Override
	public boolean isPrivate() {
		return false;
	}

	@Override
	public boolean isAbstract() {
		return false;
	}

	@Override
	public ClassModel superType() {
		return OBJECT;
	}

	@Override
	public List<ClassModel> interfaces() {
		return Collections.emptyList();
	}

	@Override
	public Collection<MethodModel> constructors() {
		return Collections.emptyList();
	}

	@Override
	public boolean isInterface() {
		return false;
	}

	@Override
	public Collection<FieldModel> fields() {
		return Collections.emptyList();
	}

	@Override
	public Collection<MethodModel> methods() {
		return Collections.emptyList();
	}

	@Override
	public List<TypeParamModel> parameters() {
		return Collections.emptyList();
	}

}
