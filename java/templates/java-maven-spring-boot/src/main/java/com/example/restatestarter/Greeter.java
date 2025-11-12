package com.example.restatestarter;

import com.example.restatestarter.request.OrderRequest;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

import static com.example.restatestarter.Utils.sendNotification;
import static com.example.restatestarter.Utils.sendReminder;

@Service
@RestateService
public class Greeter {

    private final OrderServiceClient orderServiceClient;

    public Greeter(OrderServiceClient orderServiceClient) {
        this.orderServiceClient = orderServiceClient;
    }
  @Value("${greetingPrefix}")
  private String greetingPrefix;

  public record CustomerRequest(String name) {}
  public record CustomerResponse(String message) {}


  @Handler
  public CustomerResponse greet(Context ctx, CustomerRequest req) {
    // Durably execute a set of steps; resilient against failures
    String greetingId = ctx.random().nextUUID().toString();
    ctx.run("Notification", () -> sendNotification(greetingId, req.name));
    ctx.sleep(Duration.ofSeconds(1));
    ctx.run("Reminder", () -> sendReminder(greetingId, req.name));

   // ctx.run("Order ", () -> orderServiceClient.order("Customer-1", new OrderRequest(UUID.randomUUID(), req.name)));

   // ctx.run("Order service", () -> OrderServiceClien)
    // Respond to caller
    return new CustomerResponse("You said " + greetingPrefix + " to " + req.name + "!");
  }
}


