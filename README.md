O carregamento dos dados iniciais adota uma estratégia Fail Fast. Como os arquivos CSV possuem dependências entre si, uma falha durante a interpretação pode comprometer a integridade dos relacionamentos entre os objetos. Por esse motivo, o processo é interrompido imediatamente diante de erros de leitura ou conversão, evitando a continuidade com dados inconsistentes.


em Promocional.java (16-24), a utilizacao de tais formatacoes se justifica como uma forma de nao precisar converter os falores para
double/float - mantendo em BigDecial, como mostrado no UML