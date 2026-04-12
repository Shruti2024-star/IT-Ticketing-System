import React, { useState, useEffect, useContext } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, Send, CheckCircle, Clock, User, MessageCircle, Trash2, Edit2, X, Save } from 'lucide-react';
import { ticketService } from '../service/ticketService';
import { commentService } from '../service/commentService';
import { AuthContext } from '../context/AuthContext';
import { formatDate } from '../utils/dateFormatter';

const TicketDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useContext(AuthContext);
  
  const [ticket, setTicket] = useState(null);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  const [isEditing, setIsEditing] = useState(false);
  const [editForm, setEditForm] = useState({ title: '', description: '', priority: '' });

  useEffect(() => {
    fetchTicketData();
  }, [id]);

  const fetchTicketData = async () => {
    try {
      setLoading(true);
      const ticketData = await ticketService.getTicketById(id);
      setTicket(ticketData);
      
      const commentsData = await commentService.getAllComments(id);
      setComments(commentsData);
    } catch (err) {
      console.error('Error fetching ticket details:', err);
      setError('Could not load ticket details.');
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (e) => {
    try {
      const newStatus = e.target.value;
      const updatedTicket = await ticketService.setStatus(id, { status: newStatus });
      setTicket(updatedTicket);
    } catch (err) {
      console.error('Error updating status:', err);
      alert('Failed to update status.');
    }
  };

  const handleAssign = async () => {
    try {
      const updatedTicket = await ticketService.assignTicket(id);
      setTicket(updatedTicket);
    } catch (err) {
      console.error('Error assigning ticket:', err);
      alert('Failed to assign ticket.');
    }
  };

  const handleDeleteTicket = async () => {
    if (window.confirm("Are you sure you want to permanently delete this ticket?")) {
      try {
        await ticketService.deleteTicket(id);
        navigate('/');
      } catch (err) {
        console.error('Error deleting ticket:', err);
        alert('Failed to delete ticket.');
      }
    }
  };

  const startEdit = () => {
    setEditForm({ title: ticket.title, description: ticket.description, priority: ticket.priority });
    setIsEditing(true);
  };

  const handleUpdateTicket = async (e) => {
    e.preventDefault();
    try {
      const updated = await ticketService.updateTicket(id, editForm);
      setTicket(updated);
      setIsEditing(false);
    } catch (err) {
      console.error('Error updating ticket:', err);
      alert('Failed to update ticket.');
    }
  };

  const handleDeleteComment = async (commentId) => {
    if (window.confirm("Delete this comment?")) {
        try {
            await commentService.deleteComment(commentId);
            setComments(comments.filter(c => c.id !== commentId));
        } catch(err) {
            alert('Failed to delete comment.');
        }
    }
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!newComment.trim()) return;

    try {
      await commentService.createComment(id, { message: newComment });
      setNewComment('');
      // Refresh comments
      const updatedComments = await commentService.getAllComments(id);
      setComments(updatedComments);
    } catch (err) {
      console.error('Error adding comment:', err);
      alert('Failed to post comment.');
    }
  };

  if (loading) return <div className="detail-layout"><h2>Loading ticket details...</h2></div>;
  if (error || !ticket) return <div className="glass-panel"><p style={{ color: 'var(--danger)' }}>{error || 'Ticket not found'}</p></div>;

  return (
    <div style={{ maxWidth: '1000px', margin: '0 auto' }}>
      <button 
        style={{ background: 'transparent', padding: '0', marginBottom: '1.5rem', color: 'var(--text-muted)' }} 
        onClick={() => navigate(-1)}
      >
        <ArrowLeft size={20} /> Back to Dashboard
      </button>

      <div className="detail-layout">
        <div className="main-ticket-info">
          <div className="glass-panel">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '1.5rem' }}>
              {!isEditing ? (
                  <h1 style={{ margin: 0 }}>{ticket.title}</h1>
              ) : (
                  <input type="text" value={editForm.title} onChange={e => setEditForm({...editForm, title: e.target.value})} style={{ flex: 1, marginRight: '1rem', fontSize: '2rem', fontWeight: 'bold', background: 'rgba(0,0,0,0.2)', color: 'var(--text)', border: '1px solid var(--glass-border)', padding: '0.5rem', borderRadius: '8px' }} />
              )}
              <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
                {(user?.role === 'ADMIN' || ticket.createdBy === user?.username) && !isEditing && (
                    <button onClick={startEdit} title="Edit Ticket" style={{ background: 'transparent', border: 'none', color: 'var(--text)', cursor: 'pointer', padding: '0.5rem' }}><Edit2 size={18} /></button>
                )}
                {user?.role === 'ADMIN' && !isEditing && (
                    <button onClick={handleDeleteTicket} title="Delete Ticket" style={{ background: 'transparent', border: 'none', color: 'var(--danger)', cursor: 'pointer', padding: '0.5rem' }}><Trash2 size={18} /></button>
                )}
                <span className={`badge status-${ticket.status}`}>{ticket.status}</span>
              </div>
            </div>
            
            <div style={{ background: 'rgba(0,0,0,0.2)', padding: '1.5rem', borderRadius: '12px', marginBottom: '2rem' }}>
              {!isEditing ? (
                  <p style={{ whiteSpace: 'pre-wrap', lineHeight: '1.6' }}>{ticket.description}</p>
              ) : (
                  <form onSubmit={handleUpdateTicket} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                      <textarea value={editForm.description} onChange={e => setEditForm({...editForm, description: e.target.value})} rows="5" style={{ background: 'rgba(0,0,0,0.1)', color: 'var(--text)', border: '1px solid var(--glass-border)' }} />
                      <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                          <button type="submit" className="btn-gradient" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}><Save size={16}/> Save</button>
                          <button type="button" onClick={() => setIsEditing(false)} style={{ background: 'transparent', border: '1px solid var(--text-muted)', color: 'var(--text-muted)', padding: '0.5rem 1rem', borderRadius: '8px', cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.4rem' }}><X size={16}/> Cancel</button>
                      </div>
                  </form>
              )}
            </div>

            <div className="comments-section">
              <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <MessageCircle size={20} /> Comments ({comments.length})
              </h3>
              
              <div style={{ maxHeight: '400px', overflowY: 'auto', paddingRight: '0.5rem', marginBottom: '1.5rem' }}>
                {comments.length === 0 ? (
                  <p style={{ color: 'var(--text-muted)', fontStyle: 'italic' }}>No comments yet.</p>
                ) : (
                  comments.map(comment => (
                    <div key={comment.id} className="comment-card">
                      <div className="comment-header">
                        <div className="comment-avatar">
                          {(comment.createdBy || 'U').charAt(0).toUpperCase()}
                        </div>
                        <div style={{ flex: 1 }}>
                          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                              <p style={{ fontWeight: '600', margin: 0 }}>{comment.createdBy}</p>
                              {user?.role === 'ADMIN' && (
                                  <button onClick={() => handleDeleteComment(comment.id)} title="Delete Comment" style={{ background: 'transparent', border: 'none', color: 'var(--danger)', cursor: 'pointer', padding: 0 }}><Trash2 size={14} /></button>
                              )}
                          </div>
                          <small style={{ color: 'var(--text-muted)' }}>
                            {formatDate(comment.createdAt)}
                          </small>
                        </div>
                      </div>
                      <p style={{ marginTop: '0.5rem' }}>{comment.message}</p>
                    </div>
                  ))
                )}
              </div>

              <form onSubmit={handleAddComment} style={{ display: 'flex', gap: '1rem', alignItems: 'flex-start' }}>
                <textarea
                  value={newComment}
                  onChange={(e) => setNewComment(e.target.value)}
                  placeholder="Type a completely new comment here..."
                  rows="2"
                  style={{ flex: 1, marginBottom: 0 }}
                />
                <button type="submit" className="btn-gradient">
                  <Send size={18} /> Send
                </button>
              </form>
            </div>
          </div>
        </div>

        <div className="side-ticket-info">
          <div className="glass-panel" style={{ position: 'sticky', top: '90px' }}>
            <h3 style={{ borderBottom: '1px solid var(--glass-border)', paddingBottom: '0.5rem', marginBottom: '1.5rem' }}>Details</h3>
            
            <div style={{ marginBottom: '1.5rem' }}>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '0.25rem' }}>Priority</p>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span className={`badge priority-${ticket.priority}`}>{ticket.priority}</span>
              </div>
            </div>

            <div style={{ marginBottom: '1.5rem' }}>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '0.25rem' }}>Created By</p>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <User size={16} /> {ticket.createdBy}
              </div>
            </div>

            <div style={{ marginBottom: '1.5rem' }}>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '0.25rem' }}>Assigned To</p>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                <User size={16} color={ticket.assignedTo ? 'var(--info)' : 'var(--text-muted)'} /> 
                {ticket.assignedTo ? ticket.assignedTo : <span style={{ color: 'var(--text-muted)', fontStyle: 'italic' }}>Unassigned</span>}
                
                {(!ticket.assignedTo || ticket.assignedTo !== user?.username) && (
                  <button onClick={handleAssign} style={{ fontSize: '0.8rem', padding: '0.25rem 0.5rem', background: 'var(--accent-gradient)', color: 'white', border: 'none', marginLeft: 'auto' }}>
                    Auto-Assign to Agent
                  </button>
                )}
              </div>
            </div>

            {/* Admin / Support Actions (Assuming all logged users can change status for simplicity) */}
            <div style={{ marginTop: '2rem', borderTop: '1px solid var(--glass-border)', paddingTop: '1.5rem' }}>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '0.5rem' }}>Update Status</p>
              <select value={ticket.status} onChange={handleStatusChange}>
                <option value="OPEN">OPEN</option>
                <option value="IN_PROGRESS">IN PROGRESS</option>
                <option value="RESOLVED">RESOLVED</option>
                <option value="CLOSED">CLOSED</option>
              </select>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TicketDetail;
