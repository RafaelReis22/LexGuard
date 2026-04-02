package lexguard.documents

# Por padrão, negamos tudo
default allow = false

# Regra 1: Estagiários (INTERN) podem fazer CREATE ou UPDATE em RASCUNHO
allow {
    input.user.role == "INTERN"
    input.action == "CREATE"
    input.document.status == "RASCUNHO"
}

allow {
    input.user.role == "INTERN"
    input.action == "UPDATE"
    input.document.status == "RASCUNHO"
}

allow {
    input.user.role == "INTERN"
    input.action == "READ"
    input.document.status == "RASCUNHO"
}

# Regra 2: Advogados Seniores (SENIOR_LAWYER) interagem no seu departamento
allow {
    input.user.role == "SENIOR_LAWYER"
    input.action == "PUBLISH"
    input.document.departamento == input.user.department
}

allow {
    input.user.role == "SENIOR_LAWYER"
    input.action == "READ"
    input.document.departamento == input.user.department
}

# Regra 3: Sócios (PARTNER) podem ver (READ) tudo
allow {
    input.user.role == "PARTNER"
    input.action == "READ"
}

# Regra 4: Sócios (PARTNER) podem atualizar rascunhos desde que não seja de outro dono
allow {
    input.user.role == "PARTNER"
    input.action == "UPDATE"
    input.document.status == "RASCUNHO"
    input.document.donoAtualId == input.user.id
}
