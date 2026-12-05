import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../core/auth/auth.service';

interface ContactItem {
  id: number;
  fullName: string;
  email: string;
  role: string;
}

interface MessageView {
  id: number;
  senderId: number;
  senderName: string;
  senderRole: string;
  recipientId: number;
  recipientName: string;
  recipientRole: string;
  subject: string;
  content: string;
  readByRecipient: boolean;
  sentAt: string;
}

@Component({
  selector: 'app-messages',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './messages.html',
  styleUrl: './messages.scss'
})
export class MessagesComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  contacts: ContactItem[] = [];
  messages: MessageView[] = [];
  selectedRecipientId: number | null = null;
  subject = '';
  content = '';
  loading = true;
  sending = false;
  message = '';
  error = '';

  activeMessage: MessageView | null = null;
  replyText = '';
  replying = false;

  get myUserId(): number | undefined {
    return this.auth.getCurrentUser()?.userId;
  }

  get activePeerId(): number | null {
    if (!this.activeMessage) return null;
    return this.activeMessage.senderId === this.myUserId
      ? this.activeMessage.recipientId
      : this.activeMessage.senderId;
  }

  get activePeerName(): string {
    if (!this.activeMessage) return '';
    return this.activeMessage.senderId === this.myUserId
      ? `${this.activeMessage.recipientName} (${this.activeMessage.recipientRole})`
      : `${this.activeMessage.senderName} (${this.activeMessage.senderRole})`;
  }

  private threadKey = '';
  private threadCache: MessageView[] = [];

  trackByMsg = (_: number, m: MessageView) => m.id;

  get threadMessages(): MessageView[] {
    const peerId = this.activePeerId;
    if (!peerId) return [];
    const key = `${peerId}:${this.messages.length}:${this.messages[0]?.id}`;
    if (key !== this.threadKey) {
      this.threadKey = key;
      this.threadCache = this.messages
        .filter(m => m.senderId === peerId || m.recipientId === peerId)
        .slice()
        .reverse();
    }
    return this.threadCache;
  }

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.loading = true;
    this.http.get<ContactItem[]>('http://localhost:8080/api/messages/contacts').subscribe({
      next: c => {
        this.contacts = c;
        if (!this.selectedRecipientId && c.length) {
          this.selectedRecipientId = c[0].id;
        }
      },
      error: () => {}
    });
    this.http.get<MessageView[]>('http://localhost:8080/api/messages').subscribe({
      next: m => {
        this.messages = m;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger la messagerie.';
        this.loading = false;
      }
    });
  }

  contactSupport(role: 'SECRETARY' | 'ADMIN' | 'DEPARTMENT_HEAD'): void {
    const target = this.contacts.find(c => c.role === role) || this.contacts[0];
    if (!target) return;
    this.selectedRecipientId = target.id;
    this.subject =
      role === 'SECRETARY'
        ? 'Support Scolarité ISET Sousse — Dossier de stage'
        : role === 'ADMIN'
        ? 'Support Technique StageFlow — Assistance'
        : 'Demande d’accompagnement — Chef de département';
  }

  send(): void {
    this.error = '';
    this.message = '';
    if (!this.selectedRecipientId || !this.subject.trim() || !this.content.trim()) {
      this.error = 'Sélectionnez un destinataire et remplissez l’objet et le message.';
      return;
    }
    this.sending = true;
    this.http
      .post<MessageView>('http://localhost:8080/api/messages', {
        recipientId: this.selectedRecipientId,
        subject: this.subject.trim(),
        content: this.content.trim()
      })
      .subscribe({
        next: () => {
          this.sending = false;
          this.message = 'Message envoyé avec succès.';
          this.subject = '';
          this.content = '';
          this.loadAll();
        },
        error: e => {
          this.sending = false;
          this.error = e.error?.message || 'Impossible d’envoyer le message.';
        }
      });
  }

  openThread(m: MessageView): void {
    this.activeMessage = m;
    this.replyText = '';
    if (!m.readByRecipient && m.recipientId === this.myUserId) {
      this.http.patch(`http://localhost:8080/api/messages/${m.id}/read`, {}).subscribe({
        next: () => {
          m.readByRecipient = true;
        }
      });
    }
  }

  sendReply(): void {
    const peerId = this.activePeerId;
    if (!peerId || !this.replyText.trim() || !this.activeMessage) return;
    this.replying = true;
    const subj = this.activeMessage.subject.startsWith('Re:')
      ? this.activeMessage.subject
      : `Re: ${this.activeMessage.subject}`;
    this.http
      .post<MessageView>('http://localhost:8080/api/messages', {
        recipientId: peerId,
        subject: subj,
        content: this.replyText.trim()
      })
      .subscribe({
        next: created => {
          this.replying = false;
          this.replyText = '';
          this.messages = [created, ...this.messages];
        },
        error: e => {
          this.replying = false;
          this.error = e.error?.message || 'Impossible d’envoyer la réponse.';
        }
      });
  }
}
