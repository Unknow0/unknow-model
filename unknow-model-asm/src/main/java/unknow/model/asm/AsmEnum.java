package unknow.model.asm;

import java.util.List;
import java.util.stream.Collectors;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;

import unknow.model.api.AnnotationModel;
import unknow.model.api.EnumModel;
import unknow.model.api.ModelLoader;
import unknow.model.api.PackageModel;
import unknow.model.api.TypeModel;
import unknow.model.api.impl.AbstractEnumConstant;

public class AsmEnum extends AsmClass implements EnumModel {
	private List<EnumConstant> entries;

	protected AsmEnum(ModelLoader loader, PackageModel parent, ClassNode clazz, TypeModel[] paramsClass) {
		super(loader, parent, clazz, paramsClass);
	}

	private List<EnumConstant> loadEntries() {
		return clazz.fields.stream().filter(f -> (f.access & Opcodes.ACC_ENUM) != 0).map(f -> new AsmConstant(loader, this, f)).collect(Collectors.toList());
	}

	@Override
	public List<EnumConstant> entries() {
		if (entries == null)
			entries = loadEntries();
		return entries;
	}

	public static class AsmConstant extends AbstractEnumConstant {
		private final FieldNode f;

		public AsmConstant(ModelLoader loader, EnumModel parent, FieldNode f) {
			super(loader, parent);
			this.f = f;
		}

		@Override
		public String name() {
			return f.name;
		}

		@Override
		protected List<AnnotationModel> loadAnnotations(ModelLoader loader) {
			return AsmAnnotation.from(loader, f.visibleAnnotations, f.invisibleAnnotations);
		}
	}
}
