import { useAuth0 } from "@auth0/auth0-react";
import { Shield, FileText, Lock, LogOut } from "lucide-react";

function App() {
  const { loginWithRedirect, logout, user, isAuthenticated, isLoading } = useAuth0();

  if (isLoading) {
    return <div className="auth-container"><div className="glass-panel">Carregando Sistemas de Defesa...</div></div>;
  }

  // Se não estiver logado, exibe painel VIP
  if (!isAuthenticated) {
    return (
      <div className="auth-container">
        <div className="glass-panel" style={{ textAlign: 'center', maxWidth: '400px' }}>
          <Shield size={48} color="var(--accent)" style={{ marginBottom: '1.5rem' }} />
          <h1 style={{ marginBottom: '1rem' }}>LexGuard Access</h1>
          <p style={{ color: 'var(--text-muted)', marginBottom: '2rem', lineHeight: '1.6' }}>
            Portal exclusivo para membros do escritório. Acesso restrito a usuários autorizados.
          </p>
          <button className="btn-primary" onClick={() => loginWithRedirect()}>
            <Lock size={18} />
            Fazer Login Seguro
          </button>
        </div>
      </div>
    );
  }

  // Dashboard de quem tem o crachá VIP
  return (
    <div className="dashboard-container">
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '3rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <Shield size={32} color="var(--accent)" />
          <h2>LexGuard Dashboard</h2>
        </div>
        <button className="btn-primary" style={{ background: 'transparent', border: '1px solid var(--border-color)', color: 'white' }} onClick={() => logout({ logoutParams: { returnTo: window.location.origin } })}>
          <LogOut size={18} />
          Sair
        </button>
      </header>

      <div className="glass-panel">
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', marginBottom: '2rem' }}>
          <img src={user.picture} alt={user.name} style={{ borderRadius: '50%', width: '64px', height: '64px' }}/>
          <div>
            <h3>Bem-vindo, {user.name}</h3>
            <p style={{ color: 'var(--text-muted)' }}>{user.email}</p>
          </div>
        </div>

        <hr style={{ borderColor: 'var(--border-color)', margin: '2rem 0' }} />

        <h3>Seus Documentos</h3>
        <p style={{ color: 'var(--text-muted)', marginTop: '0.5rem', marginBottom: '1.5rem' }}>
          O token do Spring Boot e OPA está ativo e seguro.
        </p>
        
        <div style={{ background: 'rgba(0,0,0,0.3)', padding: '1.5rem', borderRadius: '8px', display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <FileText color="var(--accent)" />
          <div>
            <h4>Recurso de Apelação Trabalhista - Ref: 98124/2026</h4>
            <span style={{ fontSize: '0.85rem', color: '#f59e0b' }}>Status: RASCUNHO</span>
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
