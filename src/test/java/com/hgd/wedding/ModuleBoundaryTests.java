package com.hgd.wedding;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ModuleBoundaryTests {

	private static final String BASE_PACKAGE = WeddingApplication.class.getPackageName() + ".";
	private static final JavaClasses CLASSES = new ClassFileImporter()
		.withImportOption(new ImportOption.DoNotIncludeTests())
		.importPackagesOf(WeddingApplication.class);

	@ParameterizedTest
	@ValueSource(strings = {
		"member", "product", "reservation", "cart", "groupbuy", "order", "payment", "settlement", "notification"
	})
	void 다른_도메인의_엔티티와_리포지토리를_참조하지_않는다(String domain) {
		noClasses().that().resideOutsideOfPackage(BASE_PACKAGE + domain + "..")
			.should().dependOnClassesThat().resideInAnyPackage(
				BASE_PACKAGE + domain + ".domain..",
				BASE_PACKAGE + domain + ".infrastructure.."
			)
			.check(CLASSES);
	}

	@Test
	void 상품은_공구를_참조하지_않는다() {
		noClasses().that().resideInAPackage(BASE_PACKAGE + "product..")
			.should().dependOnClassesThat().resideInAPackage(BASE_PACKAGE + "groupbuy..")
			.because("의존 방향은 공구 → 상품 하나다. 상품에 필요한 조회는 product.api에 선언하고 공구가 구현한다")
			.check(CLASSES);
	}

}
