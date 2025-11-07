import { useEffect, useState } from "react";
import axios from "../api/axiosInstance";

export default function Requests() {
  const [incoming, setIncoming] = useState([]);
  const [outgoing, setOutgoing] = useState([]);

  const loadRequests = async () => {
    try {
      const resIn = await axios.get("/swap/incoming");
      const resOut = await axios.get("/swap/outgoing");
      setIncoming(resIn.data);
      setOutgoing(resOut.data);
    } catch (err) {
      console.error("Failed to load requests:", err);
    }
  };

  useEffect(() => {
    loadRequests();
  }, []);

  const respond = async (id, accept) => {
    try {
      await axios.post(`/swap/response/${id}?accept=${accept}`);
      loadRequests(); // reload requests after accept/reject
    } catch (err) {
      console.error("Failed to respond:", err);
      alert("Failed to respond to request");
    }
  };

  return (
    <div className="page-container">
      <h2 className="page-title">Incoming Requests</h2>
      {incoming.length === 0 && <p>No incoming requests</p>}
      {incoming.map((r) => (
        <div key={r.id} className="event-item">
          <p>
            Swap Request from <strong>{r.myEvent.owner.name}</strong> for event "{r.myEvent.title}"
          </p>
          <button onClick={() => respond(r.id, true)} className="success-btn">
            Accept
          </button>
          <button onClick={() => respond(r.id, false)} className="danger-btn">
            Reject
          </button>
        </div>
      ))}

      <h2 className="page-title" style={{ marginTop: "20px" }}>
        Outgoing Requests
      </h2>
      {outgoing.length === 0 && <p>No outgoing requests</p>}
      {outgoing.map((r) => (
        <div key={r.id} className="event-item">
          <p>
            Sent to <strong>{r.theirEvent.owner.name}</strong> for event "{r.theirEvent.title}" — Status: <strong>{r.status}</strong>
          </p>
        </div>
      ))}
    </div>
  );
}
