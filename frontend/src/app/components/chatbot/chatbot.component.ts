import { Component, ElementRef, ViewChild } from '@angular/core';
import { ChatService } from '../../services/chat.service';

interface ChatMessage {
  text: string;
  sender: 'user' | 'bot';
  timestamp: Date;
}

@Component({
  selector: 'app-chatbot',
  templateUrl: './chatbot.component.html',
  styleUrls: ['./chatbot.component.css']
})
export class ChatbotComponent {
  isOpen = false;
  userInput = '';
  isLoading = false;
  messages: ChatMessage[] = [
    { text: "Bonjour ! Je suis l'assistant LabéStages. Comment puis-je vous aider ?", sender: 'bot', timestamp: new Date() }
  ];

  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;

  constructor(private chatService: ChatService) {}

  toggleChat(): void {
    this.isOpen = !this.isOpen;
    if (this.isOpen) {
      setTimeout(() => this.scrollToBottom(), 100);
    }
  }

  sendMessage(): void {
    if (!this.userInput.trim() || this.isLoading) return;

    const message = this.userInput.trim();
    this.messages.push({ text: message, sender: 'user', timestamp: new Date() });
    this.userInput = '';
    this.isLoading = true;
    this.scrollToBottom();

    this.chatService.sendMessage(message).subscribe({
      next: (res) => {
        this.messages.push({ text: res.response, sender: 'bot', timestamp: new Date() });
        this.isLoading = false;
        this.scrollToBottom();
      },
      error: () => {
        this.messages.push({ text: "Désolé, je rencontre des difficultés de connexion. Veuillez réessayer plus tard.", sender: 'bot', timestamp: new Date() });
        this.isLoading = false;
        this.scrollToBottom();
      }
    });
  }

  private scrollToBottom(): void {
    try {
      if (this.messagesContainer) {
        setTimeout(() => {
          this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
        }, 50);
      }
    } catch(err) { }
  }
}
