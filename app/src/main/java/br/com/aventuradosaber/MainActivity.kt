package br.com.aventuradosaber

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.drawable.GradientDrawable

data class Question(val prompt: String, val options: List<String>, val answer: Int, val explanation: String)
data class Lesson(val title: String, val text: String, val example: String, val questions: List<Question>)
data class Subject(val name: String, val emoji: String, val color: Int, val lessons: List<Lesson>)

class MainActivity : Activity() {
    private val purple = Color.rgb(81, 66, 170)
    private val ink = Color.rgb(42, 44, 68)
    private val prefs by lazy { getSharedPreferences("aventura", Context.MODE_PRIVATE) }
    private var points = 0
    private var completed = mutableSetOf<String>()
    private lateinit var root: LinearLayout
    private val subjects by lazy { buildSubjects() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        points = prefs.getInt("points", 0)
        completed = prefs.getStringSet("completed", emptySet())?.toMutableSet() ?: mutableSetOf()
        showHome()
    }

    private fun buildSubjects(): List<Subject> {
        fun q(p: String, opts: List<String>, a: Int, e: String) = Question(p, opts, a, e)
        fun lesson(t: String, body: String, ex: String, vararg qs: Question) = Lesson(t, body, ex, qs.toList())

        return listOf(
            Subject("Português", "📚", 0xFF4F72C9.toInt(), listOf(
                lesson("Detetives da leitura", "Ler é descobrir informações, ideias e sentimentos. Primeiro observe o título; depois leia com atenção e procure quem participa, onde acontece e o que aconteceu.", "Exemplo: em uma fábula, os animais podem agir como pessoas e a história costuma ensinar uma lição.",
                    q("O título de um texto ajuda a…", listOf("Antecipar o assunto", "Contar o final sempre", "Substituir a leitura"), 0, "O título dá pistas sobre o tema, mas é preciso ler para confirmar."),
                    q("Uma fábula geralmente apresenta…", listOf("Somente instruções", "Uma narrativa com ensinamento", "Uma lista de compras"), 1, "Fábulas são narrativas que frequentemente trazem uma moral.")
                ),
                lesson("Parágrafos e pontuação", "Um texto fica mais claro quando as ideias são organizadas em parágrafos. O ponto-final encerra uma ideia; a interrogação indica pergunta; a exclamação expressa emoção; a vírgula separa elementos ou marca pausas.", "Exemplo: Ana comprou maçãs, bananas e uvas. Que delícia!",
                    q("Qual sinal usamos no fim de uma pergunta?", listOf("Ponto-final", "Interrogação", "Vírgula"), 1, "O ponto de interrogação (?) indica pergunta."),
                    q("Qual frase está pontuada corretamente?", listOf("Onde você mora?", "Onde você mora.", "Onde, você mora!"), 0, "Perguntas diretas terminam com interrogação.")
                ),
                lesson("Palavras que dão pistas", "Substantivo nomeia pessoas, lugares, objetos e sentimentos. Adjetivo caracteriza o substantivo. Verbo indica ação, estado ou fenômeno. Sinônimos têm sentidos semelhantes; antônimos têm sentidos opostos.", "Exemplo: 'A menina alegre correu.' Menina é substantivo, alegre é adjetivo e correu é verbo.",
                    q("Na frase 'o cachorro pequeno latiu', qual é o adjetivo?", listOf("Cachorro", "Pequeno", "Latiu"), 1, "Pequeno caracteriza o cachorro."),
                    q("Qual é o antônimo de 'claro'?", listOf("Iluminado", "Brilhante", "Escuro"), 2, "Escuro expressa ideia oposta a claro.")
                )
            )),
            Subject("Matemática", "🔢", 0xFF259B83.toInt(), listOf(
                lesson("Números por toda parte", "Nosso sistema de numeração é decimal: agrupamos de dez em dez. O valor de um algarismo depende da posição que ocupa: unidade, dezena, centena, unidade de milhar e assim por diante.", "No número 3.482, o 3 vale 3.000, o 4 vale 400, o 8 vale 80 e o 2 vale 2.",
                    q("No número 5.236, quanto vale o algarismo 2?", listOf("2", "20", "200"), 2, "O 2 está na casa das centenas: vale 200."),
                    q("Qual número é maior?", listOf("4.089", "4.809", "4.098"), 1, "4.809 é maior porque tem 8 centenas.")
                ),
                lesson("As quatro operações", "Adição é juntar ou acrescentar. Subtração é retirar ou comparar. Multiplicação representa grupos iguais. Divisão reparte em partes iguais ou forma grupos.", "Se há 4 caixas com 6 lápis em cada uma, fazemos 4 × 6 = 24 lápis.",
                    q("Quanto é 238 + 145?", listOf("373", "383", "393"), 1, "238 + 145 = 383."),
                    q("24 balas repartidas igualmente entre 6 crianças dão quantas para cada?", listOf("3", "4", "6"), 1, "24 ÷ 6 = 4 balas para cada criança.")
                ),
                lesson("Frações e medidas", "A fração representa partes iguais de um todo. Em 1/4, o todo foi dividido em quatro partes iguais e consideramos uma. Medimos comprimento, massa, capacidade e tempo com unidades adequadas.", "Uma garrafa de 1 litro contém 1.000 mililitros. Meia hora tem 30 minutos.",
                    q("Em 3/4, em quantas partes iguais o inteiro foi dividido?", listOf("3", "4", "7"), 1, "O denominador 4 indica quatro partes iguais."),
                    q("Quantos centímetros há em 1 metro?", listOf("10", "100", "1.000"), 1, "1 metro equivale a 100 centímetros.")
                ),
                lesson("Formas e gráficos", "Figuras planas têm comprimento e largura, como quadrados e triângulos. Sólidos geométricos ocupam espaço, como cubos e esferas. Tabelas e gráficos organizam informações para facilitar comparações.", "Um gráfico de barras pode mostrar quantos livros cada turma leu.",
                    q("Qual objeto lembra uma esfera?", listOf("Bola", "Dado", "Lata"), 0, "A bola tem formato aproximadamente esférico."),
                    q("Para comparar quantidades por categorias, podemos usar…", listOf("Um gráfico de barras", "Uma receita", "Uma carta"), 0, "Gráficos de barras facilitam a comparação.")
                )
            )),
            Subject("Ciências", "🔬", 0xFFDB8A28.toInt(), listOf(
                lesson("Água: uma grande aventura", "A água pode estar nos estados sólido, líquido e gasoso. O gelo é água no estado sólido; a água do copo é líquida; o vapor é gasoso. A água circula na natureza pelo ciclo da água.", "Com o calor do Sol, parte da água evapora. O vapor esfria, forma nuvens e pode voltar como chuva.",
                    q("O gelo está em qual estado físico?", listOf("Sólido", "Líquido", "Gasoso"), 0, "O gelo mantém forma própria: é sólido."),
                    q("Como se chama a passagem da água líquida para vapor?", listOf("Congelamento", "Evaporação", "Fusão"), 1, "Evaporação é a passagem do líquido para o estado gasoso.")
                ),
                lesson("Seres vivos e alimentação", "Os seres vivos nascem, crescem, podem se reproduzir e morrem. Nas cadeias alimentares, plantas produzem seu próprio alimento e outros seres obtêm energia alimentando-se de plantas ou animais. Microrganismos podem ser úteis ou causar doenças.", "Uma cadeia simples: capim → gafanhoto → sapo. Cada ser participa do fluxo de energia.",
                    q("Quem produz seu próprio alimento por fotossíntese?", listOf("Plantas", "Leões", "Cogumelos"), 0, "As plantas produzem alimento usando luz, água e gás carbônico."),
                    q("Microrganismos são…", listOf("Todos prejudiciais", "Seres muito pequenos, com diferentes efeitos", "Sempre visíveis a olho nu"), 1, "Há microrganismos úteis e outros que podem causar doenças.")
                ),
                lesson("Corpo, saúde e materiais", "Alimentação variada, água, sono, higiene e atividade física ajudam a cuidar da saúde. Materiais têm propriedades diferentes e podem sofrer transformações. Separar resíduos ajuda na reciclagem.", "Lavar as mãos com água e sabão ajuda a remover sujeiras e microrganismos.",
                    q("Qual atitude ajuda a prevenir doenças?", listOf("Não lavar as mãos", "Higienizar as mãos", "Compartilhar escovas de dentes"), 1, "A higiene das mãos reduz a transmissão de microrganismos."),
                    q("Reciclar significa…", listOf("Transformar resíduos em novos materiais", "Jogar tudo no mesmo lugar", "Queimar o lixo"), 0, "A reciclagem reaproveita materiais para produzir novos itens.")
                )
            )),
            Subject("História", "🏛️", 0xFFB45B8B.toInt(), listOf(
                lesson("Como conhecemos o passado?", "História estuda as ações humanas ao longo do tempo. Fotografias, cartas, objetos, construções, relatos e documentos são fontes históricas. A memória de famílias e comunidades também ajuda a conhecer o passado.", "Uma fotografia antiga da cidade pode mostrar como as ruas e casas mudaram.",
                    q("Qual é um exemplo de fonte histórica?", listOf("Uma fotografia antiga", "Uma previsão inventada", "Um palpite sem evidência"), 0, "Fotografias podem registrar aspectos de outra época."),
                    q("A história de uma comunidade pode ser conhecida por…", listOf("Relatos e documentos", "Apenas histórias fictícias", "Somente mapas atuais"), 0, "Relatos, documentos e objetos ajudam a reconstruir o passado.")
                ),
                lesson("Povos, encontros e migrações", "O Brasil foi formado por muitos povos e culturas. Povos indígenas já viviam aqui antes da colonização e continuam presentes. Africanos e seus descendentes contribuíram profundamente para a cultura brasileira. Migrações também transformaram comunidades.", "Alimentos, palavras, festas, músicas e conhecimentos revelam contribuições culturais diversas.",
                    q("Os povos indígenas…", listOf("Existem apenas no passado", "Fazem parte do Brasil atual e de sua história", "Não possuem culturas diversas"), 1, "Há muitos povos indígenas, com línguas e culturas próprias, hoje e historicamente."),
                    q("Migração é…", listOf("Deslocamento de pessoas de um lugar para outro", "Uma estação do ano", "Uma forma de relevo"), 0, "Migração é o movimento de pessoas entre lugares.")
                ),
                lesson("Campo, cidade e patrimônio", "Cidades e comunidades mudam com o tempo. Campo e cidade mantêm relações: alimentos podem ser produzidos no campo e comercializados na cidade. Patrimônio cultural inclui lugares, festas, saberes e objetos importantes para uma comunidade.", "Uma festa tradicional pode ser patrimônio cultural porque preserva memórias e conhecimentos.",
                    q("Campo e cidade…", listOf("Não têm nenhuma relação", "Dependem um do outro em muitas atividades", "São exatamente iguais"), 1, "Produção, comércio e serviços conectam campo e cidade."),
                    q("Patrimônio cultural pode ser…", listOf("Uma festa tradicional", "Somente um produto novo", "Apenas uma estrada"), 0, "Festas, saberes e celebrações podem ser patrimônio cultural.")
                )
            )),
            Subject("Geografia", "🌎", 0xFF3C9BB5.toInt(), listOf(
                lesson("Meu lugar no mundo", "O município é uma unidade administrativa. Ele faz parte de um estado, que integra um país. Mapas, plantas, símbolos e legendas ajudam a representar e localizar lugares. Os pontos cardeais são norte, sul, leste e oeste.", "Três Coroas fica no Rio Grande do Sul, que faz parte do Brasil.",
                    q("Três Coroas é um município de qual estado?", listOf("Santa Catarina", "Rio Grande do Sul", "Paraná"), 1, "Três Coroas fica no Rio Grande do Sul."),
                    q("Quais são os quatro pontos cardeais?", listOf("Norte, sul, leste e oeste", "Frente, trás, cima e baixo", "Quente, frio, seco e úmido"), 0, "Os pontos cardeais são norte, sul, leste e oeste.")
                ),
                lesson("Paisagens e atividades humanas", "Paisagem é tudo aquilo que podemos perceber em um lugar. Há elementos naturais, como rios e montanhas, e culturais, construídos ou modificados pelas pessoas. O espaço rural e o urbano têm características e atividades diferentes.", "Uma ponte é elemento construído; um rio é elemento natural.",
                    q("Qual é um elemento natural da paisagem?", listOf("Prédio", "Ponte", "Rio"), 2, "O rio é um elemento natural."),
                    q("A agricultura é uma atividade geralmente ligada…", listOf("Ao espaço rural", "Apenas aos aeroportos", "Somente aos centros comerciais"), 0, "A agricultura está associada à produção no campo.")
                ),
                lesson("Ambiente e recursos naturais", "Água, solo, ar, plantas e minerais são recursos naturais. O consumo responsável, a redução de resíduos e a proteção de rios e florestas ajudam a conservar o ambiente. Transporte e comunicação conectam pessoas e lugares.", "Caminhar em trajetos seguros ou compartilhar transporte pode reduzir impactos ambientais.",
                    q("Qual atitude ajuda a proteger os rios?", listOf("Jogar lixo na água", "Descartar resíduos corretamente", "Desperdiçar óleo na pia"), 1, "O descarte correto evita a poluição da água."),
                    q("Mapas usam legendas para…", listOf("Explicar símbolos e cores", "Enfeitar sem informar", "Substituir todos os nomes"), 0, "A legenda explica o significado dos símbolos do mapa.")
                )
            )),
            Subject("Arte", "🎨", 0xFFE16F63.toInt(), listOf(
                lesson("Cores, formas e texturas", "A arte permite expressar ideias e sentimentos. Podemos criar com desenho, pintura, colagem, linhas, formas, cores e diferentes texturas. Cores primárias são tradicionalmente ensinadas como vermelho, amarelo e azul.", "Misturar amarelo e azul em tinta produz verde.",
                    q("Qual destas é uma cor primária no modelo tradicional de pintura?", listOf("Verde", "Amarelo", "Roxo"), 1, "Amarelo é uma das cores primárias tradicionais."),
                    q("Colagem é uma técnica que utiliza…", listOf("Materiais recortados e colados", "Apenas cálculos", "Somente corrida"), 0, "Na colagem, combinamos materiais sobre uma superfície.")
                ),
                lesson("Música, dança e teatro", "Música combina sons, ritmos e silêncios. Dança usa movimentos do corpo. Teatro cria cenas e personagens. Manifestações artísticas expressam histórias e culturas de diferentes comunidades.", "Bater palmas em diferentes velocidades é uma forma de explorar ritmo.",
                    q("O ritmo está relacionado…", listOf("À organização dos sons no tempo", "Somente às cores", "À medida de distância"), 0, "Ritmo organiza sons e pausas no tempo."),
                    q("No teatro, quem representa personagens é…", listOf("O ator ou a atriz", "O mapa", "O termômetro"), 0, "Atores e atrizes dão vida aos personagens.")
                )
            )),
            Subject("Educação Física", "⚽", 0xFF4B9B65.toInt(), listOf(
                lesson("Brincar junto é melhor", "Jogos e brincadeiras desenvolvem coordenação, equilíbrio, agilidade e convivência. Respeitar regras, cooperar e incluir colegas é tão importante quanto vencer.", "Em uma brincadeira de equipe, combinar estratégias e respeitar todos torna o jogo mais divertido.",
                    q("Em um jogo cooperativo, o objetivo principal é…", listOf("Ajudar o grupo a alcançar um objetivo", "Impedir alguém de participar", "Mudar as regras para excluir"), 0, "Jogos cooperativos valorizam colaboração e participação."),
                    q("O que devemos fazer quando alguém erra?", listOf("Zombar", "Incentivar e respeitar", "Excluir da brincadeira"), 1, "Respeito e incentivo tornam o ambiente mais seguro.")
                ),
                lesson("Movimento e cuidado", "Atividades físicas trabalham força, resistência, flexibilidade, equilíbrio e coordenação. Aquecer, hidratar-se, usar espaço seguro e respeitar os limites do corpo são cuidados importantes.", "Antes de correr, faça movimentos leves para preparar o corpo.",
                    q("Durante atividades físicas, é importante…", listOf("Ignorar a sede", "Beber água e respeitar os limites", "Continuar mesmo com dor forte"), 1, "Hidratação e atenção ao corpo são fundamentais."),
                    q("Equilíbrio é a capacidade de…", listOf("Manter ou recuperar a estabilidade", "Ler rapidamente", "Contar objetos"), 0, "Equilíbrio ajuda a manter a estabilidade do corpo.")
                )
            )),
            Subject("Ensino Religioso", "🤝", 0xFF8B78B8.toInt(), listOf(
                lesson("Respeito às diferenças", "Pessoas e comunidades podem ter diferentes crenças, religiões, filosofias e também não seguir uma religião. Conviver bem significa respeitar a liberdade de consciência e não discriminar ninguém.", "Ouvir com respeito alguém que pensa diferente é uma atitude de convivência.",
                    q("Como devemos tratar pessoas com crenças diferentes?", listOf("Com respeito", "Com apelidos ofensivos", "Sem permitir que participem"), 0, "Respeitar as diferenças é essencial para uma convivência democrática."),
                    q("Todas as pessoas têm direito…", listOf("A serem iguais em suas crenças", "À liberdade de consciência e crença", "A impor sua crença aos outros"), 1, "A liberdade de consciência e crença deve ser respeitada.")
                ),
                lesson("Símbolos, tradições e valores", "Tradições podem ser transmitidas por histórias, celebrações, músicas, textos e símbolos. Solidariedade, diálogo, empatia e cuidado com o outro ajudam a construir uma comunidade acolhedora.", "Uma celebração pode ter significados diferentes para pessoas diferentes; perguntar e escutar com respeito ajuda a aprender.",
                    q("Qual atitude demonstra empatia?", listOf("Tentar compreender o sentimento do outro", "Interromper e ridicularizar", "Ignorar quem precisa de ajuda"), 0, "Empatia é buscar compreender o que outra pessoa sente.")
                )
            )),
            Subject("Inglês", "🇬🇧", 0xFF5795C7.toInt(), listOf(
                lesson("Hello! Vamos nos apresentar", "Em inglês, usamos 'Hello' ou 'Hi' para cumprimentar. 'Good morning' é bom dia; 'Good afternoon' é boa tarde; 'Good night' é boa noite. 'My name is…' significa meu nome é…", "Exemplo: 'Hello! My name is Lucas.' = Olá! Meu nome é Lucas.",
                    q("O que significa 'Hello'?", listOf("Tchau", "Olá", "Obrigado"), 1, "Hello significa olá."),
                    q("Como dizemos 'Meu nome é Ana'?", listOf("My name is Ana", "Good night Ana", "I am blue"), 0, "My name is significa meu nome é.")
                ),
                lesson("Colors, numbers and family", "Colors são cores: red (vermelho), blue (azul), yellow (amarelo), green (verde). Numbers: one (1), two (2), three (3), four (4), five (5). Family inclui mother (mãe), father (pai), sister (irmã) e brother (irmão).", "'I have two brothers' significa 'Eu tenho dois irmãos'.",
                    q("Qual é a tradução de 'blue'?", listOf("Azul", "Verde", "Amarelo"), 0, "Blue significa azul."),
                    q("Como se diz 'três' em inglês?", listOf("Two", "Three", "Four"), 1, "Three significa três.")
                ),
                lesson("School things and animals", "School things são objetos escolares: book (livro), pencil (lápis), pen (caneta), ruler (régua). Animals: dog (cachorro), cat (gato), bird (pássaro), fish (peixe).", "'This is my book' significa 'Este é meu livro'.",
                    q("O que significa 'pencil'?", listOf("Caneta", "Lápis", "Livro"), 1, "Pencil significa lápis."),
                    q("Qual palavra significa gato?", listOf("Dog", "Bird", "Cat"), 2, "Cat significa gato.")
                )
            ))
        )
    }

    private fun bg(color: Int, radius: Float = 22f): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(s: String, size: Float = 16f, color: Int = ink, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(dp(2), dp(4), dp(2), dp(4))
        }

    private fun button(label: String, color: Int = purple, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = bg(color, dp(16).toFloat())
            setOnClickListener { onClick() }
        }

    private fun setup(title: String, subtitle: String? = null) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(247, 247, 253))
            setPadding(dp(18), dp(14), dp(18), dp(18))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = bg(purple, dp(22).toFloat())
        }

        header.addView(text(title, 25f, Color.WHITE, true))
        if (subtitle != null) header.addView(text(subtitle, 14f, Color.WHITE))

        root.addView(header)
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        root.tag = content
    }

    private fun content() = root.tag as LinearLayout

    private fun addCard(parent: LinearLayout, color: Int = Color.WHITE, block: LinearLayout.() -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = bg(color, dp(18).toFloat())
            block()
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, dp(10), 0, dp(2))
        parent.addView(card, lp)
    }

    private fun showHome() {
        setup("🌟 Aventura do Saber", "4º ano • Aprender, brincar e descobrir!")
        val c = content()

        addCard(c, Color.rgb(255, 248, 220)) {
            addView(text("🏆 $points pontos", 22f, ink, true))
            addView(text("${completed.size} aulas concluídas • Continue sua aventura!", 14f))
        }

        addCard(c) {
            addView(text("Olá, explorador(a)! 👋", 20f, purple, true))
            addView(text("Escolha uma matéria, estude a missão e responda ao desafio para ganhar estrelas. Você consegue!", 15f))
        }

        subjects.forEach { s ->
            val done = s.lessons.count { completed.contains(s.name + "|" + it.title) }
            addCard(c) {
                val row = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                row.addView(text("${s.emoji}  ${s.name}", 19f, s.color, true), LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(text("$done/${s.lessons.size} ⭐", 14f, ink, true))
                addView(row)
                addView(text("${s.lessons.size} missões para aprender", 13f))
                addView(button("Explorar matéria", s.color) { showSubject(s) })
            }
        }

        c.addView(button("🎯 Revisão geral", purple) { showReview() })
        c.addView(text("Dica: leia a explicação antes de começar o quiz. Errar faz parte de aprender! 💜", 13f))
    }

    private fun showSubject(s: Subject) {
        setup("${s.emoji} ${s.name}", "Escolha uma missão. Cada aula tem explicação e desafio.")
        val c = content()

        s.lessons.forEachIndexed { i, l ->
            val key = s.name + "|" + l.title
            addCard(c) {
                addView(text("MISSÃO ${i + 1}", 12f, s.color, true))
                addView(text(l.title, 19f, ink, true))
                addView(text(if (completed.contains(key)) "✅ Concluída" else "⭐ Ainda não concluída", 13f))
                addView(button("Começar missão") { showLesson(s, l) })
            }
        }

        c.addView(button("← Voltar ao início") { showHome() })
    }

    private fun showLesson(s: Subject, l: Lesson) {
        setup(l.title, "${s.emoji} ${s.name} • Hora de aprender!")
        val c = content()

        addCard(c, Color.WHITE) {
            addView(text("📖 Vamos descobrir!", 20f, s.color, true))
            addView(text(l.text, 17f))
        }

        addCard(c, Color.rgb(232, 244, 255)) {
            addView(text("💡 Exemplo do dia a dia", 17f, Color.rgb(35, 105, 150), true))
            addView(text(l.example, 16f))
        }

        addCard(c, Color.rgb(255, 248, 220)) {
            addView(text("🧠 Preparado para o desafio?", 18f, ink, true))
            addView(text("Responda às perguntas para conquistar pontos.", 14f))
            addView(button("Começar quiz 🚀") { showQuiz(s, l, 0, 0) })
        }

        c.addView(button("← Voltar às missões") { showSubject(s) })
    }

    private fun showQuiz(s: Subject, l: Lesson, index: Int, correct: Int) {
        if (index >= l.questions.size) {
            val key = s.name + "|" + l.title
            val already = completed.contains(key)
            val earned = if (already) 0 else correct * 10

            if (!already && correct > 0) completed.add(key)
            points += earned
            prefs.edit().putInt("points", points).putStringSet("completed", completed).apply()

            setup("🏁 Missão finalizada!", "Você chegou ao fim deste desafio.")
            val c = content()

            addCard(c, Color.rgb(255, 248, 220)) {
                addView(text(if (correct == l.questions.size) "🌟 INCRÍVEL!" else "👏 MUITO BEM!", 24f, purple, true))
                addView(text("Você acertou $correct de ${l.questions.size} perguntas.", 18f, ink, true))
                addView(text(if (already) "Esta missão já estava concluída. Revise quando quiser!" else "Você ganhou $earned pontos!", 16f))
            }

            c.addView(button("Continuar aprendendo") { showSubject(s) })
            c.addView(button("Voltar ao início") { showHome() })
            return
        }

        val q = l.questions[index]
        setup("🧩 Desafio ${index + 1} de ${l.questions.size}", s.name + " • Pense com calma!")
        val c = content()

        addCard(c) {
            addView(text(q.prompt, 20f, ink, true))

            val group = RadioGroup(this@MainActivity).apply {
                orientation = RadioGroup.VERTICAL
            }

            q.options.forEachIndexed { i, opt ->
                val rb = RadioButton(this@MainActivity).apply {
                    text = opt
                    textSize = 16f
                    id = View.generateViewId()
                    setPadding(dp(4), dp(8), dp(4), dp(8))
                    tag = i
                }
                group.addView(rb)
            }

            addView(group)

            val feedback = text("", 15f, ink, true)
            addView(feedback)

            lateinit var checkButton: Button
            checkButton = button("Conferir resposta") {
                val selected = group.checkedRadioButtonId

                if (selected == -1) {
                    feedback.text = "Escolha uma alternativa antes de continuar."
                    feedback.setTextColor(Color.RED)
                } else {
                    val rb = findViewById<RadioButton>(selected)
                    val ok = (rb.tag as Int) == q.answer

                    feedback.text = (if (ok) "✅ Muito bem! " else "💡 Vamos aprender: ") + q.explanation
                    feedback.setTextColor(if (ok) Color.rgb(28, 130, 78) else Color.rgb(170, 95, 20))

                    group.isEnabled = false
                    for (i in 0 until group.childCount) group.getChildAt(i).isEnabled = false

                    checkButton.isEnabled = false
                    checkButton.text = "Resposta registrada"

                    val nextBtn = button(if (index == l.questions.size - 1) "Ver resultado" else "Próxima pergunta →") {
                        showQuiz(s, l, index + 1, correct + (if (ok) 1 else 0))
                    }

                    c.addView(nextBtn)
                }
            }

            addView(checkButton)
        }

        c.addView(text("Dica: leia todas as alternativas antes de escolher.", 13f))
    }

    private fun showReview() {
        setup("🎯 Revisão geral", "Um desafio rápido para relembrar o que você estudou.")

        val all = subjects.flatMap { s ->
            s.lessons.flatMap { l ->
                l.questions.map { Triple(s, it, l) }
            }
        }.shuffled().take(8)

        val c = content()

        addCard(c) {
            addView(text("A revisão reúne perguntas de várias matérias. Escolha uma disciplina na tela inicial para estudar mais.", 16f))
            addView(text("Você já conquistou $points pontos! ⭐", 18f, purple, true))
        }

        all.forEachIndexed { i, item ->
            val (s, q, l) = item

            addCard(c) {
                addView(text("${i + 1}. ${s.emoji} ${s.name}", 13f, s.color, true))
                addView(text(q.prompt, 17f, ink, true))

                val group = RadioGroup(this@MainActivity).apply {
                    orientation = RadioGroup.VERTICAL
                }

                q.options.forEachIndexed { j, opt ->
                    group.addView(RadioButton(this@MainActivity).apply {
                        text = opt
                        textSize = 15f
                        id = View.generateViewId()
                        tag = j
                    })
                }

                addView(group)

                val result = text("", 14f, ink, true)
                addView(result)

                lateinit var reviewCheck: Button
                reviewCheck = button("Conferir") {
                    if (group.checkedRadioButtonId == -1) {
                        result.text = "Escolha uma resposta."
                    } else {
                        val selected = findViewById<RadioButton>(group.checkedRadioButtonId).tag as Int
                        val ok = selected == q.answer

                        result.text = if (ok) "✅ Correto! " else "💡 " + q.explanation

                        if (ok) {
                            points += 5
                            prefs.edit().putInt("points", points).apply()
                        }

                        for (j in 0 until group.childCount) group.getChildAt(j).isEnabled = false
                        reviewCheck.isEnabled = false
                    }
                }

                addView(reviewCheck)
            }
        }

        c.addView(button("Finalizar revisão e voltar") { showHome() })
    }
}
