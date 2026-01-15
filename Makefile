# Limpa e gera o JAR, Sources e Javadocs
build_full:
	mvn clean package -DskipTests

# Instala localmente no seu computador (~/.m2)
install_local:
	mvn clean install -DskipTests

# Atalho para rodar os testes antes de buildar
test_and_build:
	mvn clean package

build_jar:
    mvn install:install-file -Dfile="target/teasydoc-1.0.0.jar" -DgroupId="ao.biprotic" -DartifactId="teasydoc" -Dversion="1.0.0" -Dpackaging=jar