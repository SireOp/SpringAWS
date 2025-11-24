package com.myorg;

import java.util.List;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.iam.PolicyStatement;
import software.amazon.awscdk.services.iam.Role;
import software.amazon.awscdk.services.iam.ServicePrincipal;
import software.amazon.awscdk.services.pipes.CfnPipe;
import software.amazon.awscdk.services.sns.Topic;
import software.amazon.awscdk.services.sns.subscriptions.EmailSubscription;
import software.amazon.awscdk.services.sqs.Queue;
import software.constructs.Construct;

public class InfraStack extends Stack {

    public InfraStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public InfraStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        // 1) SQS queue for account events
        Queue accountEventsQueue = Queue.Builder.create(this, "AccountEventsQueue")
                .queueName("account-events-queue")
                .build();

        // Export queue URL so the Spring Boot app can use it
        CfnOutput.Builder.create(this, "AccountEventsQueueUrl")
                .value(accountEventsQueue.getQueueUrl())
                .exportName("AccountEventsQueueUrl")
                .build();

        // 2) SNS topic for notifications
        Topic notificationsTopic = Topic.Builder.create(this, "AccountNotificationsTopic")
                .topicName("account-notifications-topic")
                .build();

        // 3) Email subscription (replace with your real email)
        notificationsTopic.addSubscription(
                new EmailSubscription("your-email@example.com")
        );

        // 4) Role for EventBridge Pipes to read SQS and publish SNS
        Role pipeRole = Role.Builder.create(this, "AccountEventsPipeRole")
                .assumedBy(new ServicePrincipal("pipes.amazonaws.com"))
                .build();

        pipeRole.addToPolicy(PolicyStatement.Builder.create()
                .actions(List.of("sqs:ReceiveMessage", "sqs:DeleteMessage", "sqs:GetQueueAttributes"))
                .resources(List.of(accountEventsQueue.getQueueArn()))
                .build());

        pipeRole.addToPolicy(PolicyStatement.Builder.create()
                .actions(List.of("sns:Publish"))
                .resources(List.of(notificationsTopic.getTopicArn()))
                .build());

        // 5) EventBridge Pipe: SQS -> SNS
        CfnPipe.Builder.create(this, "AccountEventsPipe")
                .roleArn(pipeRole.getRoleArn())
                .source(accountEventsQueue.getQueueArn())
                .sourceParameters(
                        CfnPipe.PipeSourceParametersProperty.builder()
                                .sqsQueueParameters(
                                        CfnPipe.PipeSourceSqsQueueParametersProperty.builder()
                                                .batchSize(1)
                                                .build()
                                )
                                .build()
                )
                .target(notificationsTopic.getTopicArn())
                .build();
    }
}
