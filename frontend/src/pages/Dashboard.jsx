import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { PlusCircle, Search, Ticket as TicketIcon } from 'lucide-react';
import { ticketService } from '../service/ticketService';
import { formatDate } from '../utils/dateFormatter';

const Dashboard = () => {
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchTickets();
  }, []);

  const fetchTickets = async () => {
    try {
      const data = await ticketService.getAllTickets();
      setTickets(data);
      setLoading(false);
    } catch (err) {
      console.error('Error fetching tickets:', err);
      setError('Failed to load tickets. Please try again.');
      setLoading(false);
    }
  };

  if (loading) return <div className="detail-layout"><h2>Loading tickets...</h2></div>;
  if (error) return <div className="glass-panel"><p style={{ color: 'var(--danger)' }}>{error}</p></div>;

  return (
    <div>
      <div className="dashboard-header">
        <div>
          <h1>Tickets Dashboard</h1>
          <p className="text-muted" style={{ color: 'var(--text-muted)' }}>Manage and track your IT requests</p>
        </div>
        <Link to="/create-ticket">
          <button className="btn-gradient">
            <PlusCircle size={20} /> New Ticket
          </button>
        </Link>
      </div>

      {tickets.length === 0 ? (
        <div className="glass-panel" style={{ textAlign: 'center', padding: '4rem' }}>
          <TicketIcon size={64} style={{ color: 'var(--text-muted)', marginBottom: '1rem' }} />
          <h2>No tickets found</h2>
          <p style={{ color: 'var(--text-muted)' }}>Get started by creating a new ticket.</p>
        </div>
      ) : (
        <div className="tickets-grid">
          {tickets.map(ticket => (
            <Link to={`/ticket/${ticket.id}`} key={ticket.id} className={`glass-panel ticket-card priority-${ticket.priority}`}>
              <div className="ticket-header">
                <h3 className="ticket-title">{ticket.title}</h3>
                <span className={`badge status-${ticket.status}`}>{ticket.status}</span>
              </div>
              <p style={{ color: 'var(--text-muted)', marginBottom: '1rem', fontSize: '0.9rem', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                {ticket.description}
              </p>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                <span>By: {ticket.createdBy}</span>
                <span>{formatDate(ticket.createdAt)}</span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
};

export default Dashboard;
