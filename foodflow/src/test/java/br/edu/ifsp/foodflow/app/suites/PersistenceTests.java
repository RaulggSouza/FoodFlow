package br.edu.ifsp.foodflow.app.suites;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SelectPackages({"br.edu.ifsp.foodflow.app.infra.persistence"})
@SuiteDisplayName("Todos os testes de persistência")
@IncludeTags({"PersistenceTest"})
public class PersistenceTests {
}
