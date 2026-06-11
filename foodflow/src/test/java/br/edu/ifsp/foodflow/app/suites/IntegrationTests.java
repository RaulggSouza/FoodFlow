package br.edu.ifsp.foodflow.app.suites;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SelectPackages({"br.edu.ifsp.foodflow.app.infra.persistence", "br.edu.ifsp.foodflow.app.web.controllers"})
@SuiteDisplayName("Todos os testes de integração")
@IncludeTags({"IntegrationTest"})
public class IntegrationTests {
}
