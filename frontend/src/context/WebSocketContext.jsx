import React, { createContext, useContext, useEffect, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import toast from 'react-hot-toast';
import { useAuth } from './AuthContext';
import { notificationApi } from '../api/endpoints';

const WebSocketContext = createContext(null);

export function WebSocketProvider({ children }) {
  const { token, user } = useAuth();
  const [unreadCount, setUnreadCount] = useState(0);
  const [notifications, setNotifications] = useState([]);
  const [connected, setConnected] = useState(false);

  const refreshNotifications = async () => {
    if (!token) return;
    try {
      const [listRes, countRes] = await Promise.all([
        notificationApi.list({ page: 0, size: 15 }),
        notificationApi.unreadCount(),
      ]);
      setNotifications(listRes.data.content || []);
      setUnreadCount(countRes.data.unreadCount || 0);
    } catch {
      // Ignore transient poll errors
    }
  };

  useEffect(() => {
    if (!token || !user) {
      setConnected(false);
      setNotifications([]);
      setUnreadCount(0);
      return;
    }

    refreshNotifications();

    const wsUrl = import.meta.env.VITE_WS_URL || '/ws';
    const client = new Client({
      webSocketFactory: () => new SockJS(wsUrl),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        setConnected(true);
        client.subscribe('/user/queue/notifications', (msg) => {
          try {
            const notif = JSON.parse(msg.body);
            setNotifications((prev) => [notif, ...prev.slice(0, 14)]);
            setUnreadCount((c) => c + 1);
            toast(notif.title, { icon: '🩸' });
          } catch {
            // ignore malformed frame
          }
        });
        client.subscribe('/topic/emergencies', (msg) => {
          try {
            const alert = JSON.parse(msg.body);
            if (user.role === 'HOSPITAL' || user.role === 'ADMIN') {
              toast(`Emergency Broadcast: ${alert.requestCode} (${alert.radiusKm} km)`, { icon: '🚨' });
            }
          } catch {
            // ignore
          }
        });
      },
      onDisconnect: () => setConnected(false),
    });

    client.activate();
    return () => {
      client.deactivate();
    };
  }, [token, user?.email]);

  const markRead = async (id) => {
    await notificationApi.markRead(id);
    setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    setUnreadCount((c) => Math.max(0, c - 1));
  };

  const markAllRead = async () => {
    await notificationApi.markAllRead();
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    setUnreadCount(0);
  };

  return (
    <WebSocketContext.Provider
      value={{ connected, unreadCount, notifications, refreshNotifications, markRead, markAllRead }}
    >
      {children}
    </WebSocketContext.Provider>
  );
}

export const useWebSocket = () => useContext(WebSocketContext);
